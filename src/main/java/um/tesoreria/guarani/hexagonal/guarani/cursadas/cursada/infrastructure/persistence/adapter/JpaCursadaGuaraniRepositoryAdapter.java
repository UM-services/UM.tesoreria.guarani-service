package um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.in.FindAlumnoGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.CursadaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.PlanMateriaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.ports.out.CursadaGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.entity.ElementoPlanGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.entity.InscripcionCursadaGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.entity.PeriodoGenericoGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.entity.PeriodoGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.mapper.CursadaGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.repository.JpaElementoPlanGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.repository.JpaInscripcionCursadaGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.repository.JpaPeriodoGenericoGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.repository.JpaPeriodoGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.ports.in.FindPropuestaGuaraniUseCase;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class JpaCursadaGuaraniRepositoryAdapter implements CursadaGuaraniRepository {

    // Estado 'A' (Aceptada) de sga_inscripciones_estados. Las bajas se borran de la tabla.
    static final String ESTADO_ACEPTADA = "A";

    private final JpaInscripcionCursadaGuaraniRepository jpaInscripcionRepository;
    private final JpaElementoPlanGuaraniRepository jpaElementoPlanRepository;
    private final JpaPeriodoGenericoGuaraniRepository jpaPeriodoGenericoRepository;
    private final JpaPeriodoGuaraniRepository jpaPeriodoGuaraniRepository;
    private final CursadaGuaraniMapper mapper;
    private final FindAlumnoGuaraniUseCase findAlumnoGuaraniUseCase;
    private final FindPropuestaGuaraniUseCase findPropuestaGuaraniUseCase;

    private record ParPlan(Integer planVersion, Integer elemento) {
    }

    private record PropuestaDatos(String nombre, Integer responsableAcademica) {
    }

    @Override
    @Transactional(readOnly = true)
    public List<CursadaGuarani> findAllByAlumnoInAndAnioAcademico(Collection<Integer> alumnos, Integer anioAcademico) {
        var inscripciones = jpaInscripcionRepository
                .findAllByAlumnoInAndEstadoAndComisionRel_PeriodoLectivoRel_PeriodoRel_AnioAcademico(
                        alumnos, ESTADO_ACEPTADA, BigDecimal.valueOf(anioAcademico));
        if (inscripciones.isEmpty()) {
            return List.of();
        }
        Map<ParPlan, List<ElementoPlanGuaraniEntity>> planes = planesPorPar(inscripciones);
        Map<Integer, PropuestaDatos> propuestas = new HashMap<>();
        Map<Integer, String> nombresPeriodo = nombresPeriodo(planes);
        return inscripciones.stream()
                .map(inscripcion -> {
                    var alumno = findAlumnoGuaraniUseCase.findByAlumnoId(inscripcion.getAlumno()).orElse(null);
                    Integer propuestaId = alumno == null ? null : alumno.getPropuesta();
                    var datos = propuestas.computeIfAbsent(propuestaId, this::propuestaDatos);
                    var par = new ParPlan(inscripcion.getPlanVersion(), inscripcion.getComisionRel().getElemento());
                    return mapper.toDomain(
                            inscripcion,
                            planes.getOrDefault(par, List.of()),
                            propuestaId,
                            datos.nombre(),
                            datos.responsableAcademica(),
                            nombresPeriodo,
                            alumno == null ? null : alumno.getAnioCursada());
                })
                .toList();
    }

    // IN independientes traen combinaciones de más: se reagrupa por el par exacto.
    private Map<ParPlan, List<ElementoPlanGuaraniEntity>> planesPorPar(List<InscripcionCursadaGuaraniEntity> inscripciones) {
        Set<Integer> planVersiones = inscripciones.stream()
                .map(InscripcionCursadaGuaraniEntity::getPlanVersion)
                .collect(Collectors.toSet());
        Set<Integer> elementos = inscripciones.stream()
                .map(inscripcion -> inscripcion.getComisionRel().getElemento())
                .collect(Collectors.toSet());
        return jpaElementoPlanRepository
                .findAllByPlanVersionInAndElementoRevisionRel_ElementoIn(planVersiones, elementos).stream()
                .collect(Collectors.groupingBy(plan ->
                        new ParPlan(plan.getPlanVersion(), plan.getElementoRevisionRel().getElemento())));
    }

    // Nombres de los períodos genéricos que usan los planes; sin períodos en el plan no se consulta.
    private Map<Integer, String> nombresPeriodo(Map<ParPlan, List<ElementoPlanGuaraniEntity>> planes) {
        Set<Integer> ids = planes.values().stream()
                .flatMap(List::stream)
                .map(ElementoPlanGuaraniEntity::getPeriodoDeCursada)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Map.of();
        }
        return jpaPeriodoGenericoRepository.findAllById(ids).stream()
                .filter(generico -> generico.getNombre() != null)
                .collect(Collectors.toMap(PeriodoGenericoGuaraniEntity::getPeriodoGenerico, PeriodoGenericoGuaraniEntity::getNombre));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlanMateriaGuarani> findPlanMateriasByPlanVersion(Integer planVersion) {
        if (planVersion == null) {
            return List.of();
        }
        // Una materia puede tener más de una fila por revisiones: se conserva la de mayor elementoPlan.
        Map<Integer, ElementoPlanGuaraniEntity> unicas = new LinkedHashMap<>();
        for (ElementoPlanGuaraniEntity plan : jpaElementoPlanRepository.findAllByPlanVersion(planVersion)) {
            if (plan.getElementoRevisionRel() == null || plan.getElementoRevisionRel().getElemento() == null) {
                continue;
            }
            Integer elemento = plan.getElementoRevisionRel().getElemento();
            ElementoPlanGuaraniEntity actual = unicas.get(elemento);
            if (actual == null || (plan.getElementoPlan() != null && actual.getElementoPlan() != null
                    && plan.getElementoPlan() > actual.getElementoPlan())) {
                unicas.put(elemento, plan);
            }
        }
        return unicas.values().stream()
                .map(plan -> PlanMateriaGuarani.builder()
                        .materiaId(plan.getElementoRevisionRel().getElemento())
                        .anioPlan(plan.getAnioDeCursada() == null ? null : plan.getAnioDeCursada().intValue())
                        .periodo(um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.PeriodoCursada
                                .desde(plan.getPeriodoDeCursada()))
                        .build())
                .toList();
    }

    @Override
    public List<Integer> findAniosLectivos() {
        return jpaPeriodoGuaraniRepository.findAllByPeriodoGenerico(1).stream()
                .map(PeriodoGuaraniEntity::getAnioAcademico)
                .filter(Objects::nonNull)
                .map(BigDecimal::intValue)
                .distinct()
                .sorted(Comparator.reverseOrder())
                .toList();
    }

    // Sin responsables: null. Con varias: la de menor id, y se avisa (sin datos personales).
    private PropuestaDatos propuestaDatos(Integer propuestaId) {
        if (propuestaId == null) {
            return new PropuestaDatos(null, null);
        }
        var propuestaOptional = findPropuestaGuaraniUseCase.findByPropuestaId(propuestaId);
        if (propuestaOptional.isEmpty()) {
            return new PropuestaDatos(null, null);
        }
        var propuesta = propuestaOptional.get();
        List<Integer> ids = new ArrayList<>();
        if (propuesta.getResponsablesAcademicas() != null) {
            for (var row : propuesta.getResponsablesAcademicas()) {
                if (row.getResponsableAcademica() != null) {
                    ids.add(row.getResponsableAcademica());
                }
            }
        }
        ids.sort(Comparator.naturalOrder());
        if (ids.size() > 1) {
            log.warn("Propuesta {} con {} responsables académicas: se usa la de menor id", propuestaId, ids.size());
        }
        return new PropuestaDatos(propuesta.getNombre(), ids.isEmpty() ? null : ids.get(0));
    }
}

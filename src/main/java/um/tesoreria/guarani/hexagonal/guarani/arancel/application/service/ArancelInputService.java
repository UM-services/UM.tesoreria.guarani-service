package um.tesoreria.guarani.hexagonal.guarani.arancel.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.application.service.AlumnoGuaraniService;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.web.dto.ArancelInputRequest;
import um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.web.dto.ArancelInputResponse;
import um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.web.dto.ArancelMateriaResponse;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.application.service.CursadaGuaraniService;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.CursadaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.PeriodoCursada;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.PlanMateriaGuarani;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Snapshot de sólo lectura para el cálculo de arancel de grado.
 *
 * <p>Devuelve las materias que cursa el alumno y todas las materias del plan, con
 * {@code anioPlan} y período. El cálculo (selección de curso, umbral y tipo) se hace
 * en tesoreria-core; este servicio no decide ni escribe nada.</p>
 */
@Service
@RequiredArgsConstructor
public class ArancelInputService {

    private final AlumnoGuaraniService alumnoService;
    private final CursadaGuaraniService cursadaService;

    public ArancelInputResponse getInput(ArancelInputRequest request) {
        List<String> advertencias = new ArrayList<>();

        List<AlumnoGuarani> alumnos = alumnoService.getAllByNroDocumento(request.getDocumento()).stream()
                .filter(alumno -> request.getUbicacionId() == null
                        || Objects.equals(alumno.getUbicacion(), request.getUbicacionId()))
                .filter(alumno -> request.getPlanVersion() == null
                        || Objects.equals(alumno.getPlanVersion(), request.getPlanVersion()))
                .toList();

        if (alumnos.isEmpty()) {
            advertencias.add("No se encontró alumno para el documento y filtros indicados");
            List<ArancelMateriaResponse> plan = planMaterias(request.getPlanVersion()).stream()
                    .map(this::toResponse)
                    .toList();
            return response(null, request, request.getPlanVersion(), List.of(), plan, advertencias);
        }

        AlumnoGuarani alumno = alumnos.get(0);
        if (alumnos.size() > 1) {
            advertencias.add("Más de un alumno para el documento; se usa el primero (alumno "
                    + alumno.getAlumno() + ")");
        }

        Set<Integer> alumnoIds = alumnos.stream()
                .map(AlumnoGuarani::getAlumno)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        List<CursadaGuarani> cursadas = cursadaService
                .getByAlumnoInAndAnioAcademico(alumnoIds, request.getAnioAcademico()).stream()
                .filter(cursada -> request.getResponsableAcademicaId() == null
                        || Objects.equals(cursada.getResponsableAcademica(), request.getResponsableAcademicaId()))
                .toList();

        Integer planVersion = resolverPlanVersion(request.getPlanVersion(), alumno, cursadas, advertencias);
        List<PlanMateriaGuarani> plan = planMaterias(planVersion);

        List<ArancelMateriaResponse> materias = materias(cursadas, advertencias);
        List<ArancelMateriaResponse> planResponse = plan.stream()
                .map(this::toResponse)
                .toList();

        if (cursadas.isEmpty()) {
            advertencias.add("El alumno no tiene materias en el ciclo lectivo indicado");
        }
        if (planResponse.isEmpty()) {
            advertencias.add("No se encontraron materias para el plan " + planVersion);
        }

        return response(alumno, request, planVersion, materias, planResponse, advertencias);
    }

    private Integer resolverPlanVersion(Integer solicitado, AlumnoGuarani alumno,
                                        List<CursadaGuarani> cursadas, List<String> advertencias) {
        if (solicitado != null) {
            return solicitado;
        }
        if (alumno.getPlanVersion() != null) {
            return alumno.getPlanVersion();
        }
        Set<Integer> planes = cursadas.stream()
                .map(CursadaGuarani::getPlanVersion)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (planes.size() > 1) {
            advertencias.add("El alumno tiene más de un plan_version; se usa el menor");
        }
        return planes.stream().min(Integer::compareTo).orElse(null);
    }

    private List<PlanMateriaGuarani> planMaterias(Integer planVersion) {
        if (planVersion == null) {
            return List.of();
        }
        List<PlanMateriaGuarani> plan = cursadaService.getPlanMaterias(planVersion);
        return plan == null ? List.of() : plan;
    }

    private List<ArancelMateriaResponse> materias(List<CursadaGuarani> cursadas, List<String> advertencias) {
        Map<String, ArancelMateriaResponse> unicas = new LinkedHashMap<>();
        boolean conOtro = false;
        for (CursadaGuarani cursada : cursadas) {
            String periodo = periodo(cursada.getPeriodo());
            if (PeriodoCursada.OTRO.name().equals(periodo)) {
                conOtro = true;
            }
            String key = cursada.getActividadCodigo() + "|" + cursada.getAnioPlan() + "|" + periodo;
            unicas.putIfAbsent(key, ArancelMateriaResponse.builder()
                    .materiaId(cursada.getActividadCodigo())
                    .nombre(cursada.getActividadNombre())
                    .anioPlan(cursada.getAnioPlan())
                    .periodo(periodo)
                    .build());
        }
        if (conOtro) {
            advertencias.add("Hay materias con período OTRO; no se contabilizan en los semestres");
        }
        return List.copyOf(unicas.values());
    }

    private ArancelMateriaResponse toResponse(PlanMateriaGuarani materia) {
        return ArancelMateriaResponse.builder()
                .materiaId(String.valueOf(materia.getMateriaId()))
                .anioPlan(materia.getAnioPlan())
                .periodo(periodo(materia.getPeriodo()))
                .build();
    }

    private String periodo(PeriodoCursada periodo) {
        return periodo == null ? PeriodoCursada.OTRO.name() : periodo.name();
    }

    private ArancelInputResponse response(AlumnoGuarani alumno, ArancelInputRequest request,
                                          Integer planVersion, List<ArancelMateriaResponse> materias,
                                          List<ArancelMateriaResponse> planMaterias,
                                          List<String> advertencias) {
        return ArancelInputResponse.builder()
                .alumno(alumno == null ? null : alumno.getAlumno())
                .persona(alumno == null ? null : alumno.getPersona())
                .documento(request.getDocumento())
                .planVersion(planVersion)
                .anioAcademico(request.getAnioAcademico())
                .materias(materias)
                .planMaterias(planMaterias)
                .advertencias(advertencias)
                .build();
    }
}

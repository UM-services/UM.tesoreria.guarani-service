package um.tesoreria.guarani.hexagonal.guarani.arancel.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelAlumno;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelCursada;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelInputConsulta;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelInputResultado;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelMateriaResultado;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelPlanMateria;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.ports.out.ArancelAlumnoGateway;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.ports.out.ArancelCursadaGateway;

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

    private static final String PERIODO_OTRO = "OTRO";

    private final ArancelAlumnoGateway alumnoGateway;
    private final ArancelCursadaGateway cursadaGateway;

    public ArancelInputResultado getInput(ArancelInputConsulta request) {
        List<String> advertencias = new ArrayList<>();

        List<ArancelAlumno> alumnos = alumnoGateway.findByDocumento(request.getDocumento()).stream()
                .filter(alumno -> request.getUbicacionId() == null
                        || Objects.equals(alumno.getUbicacion(), request.getUbicacionId()))
                .filter(alumno -> request.getPlanVersion() == null
                        || Objects.equals(alumno.getPlanVersion(), request.getPlanVersion()))
                .toList();

        if (alumnos.isEmpty()) {
            advertencias.add("No se encontró alumno para el documento y filtros indicados");
            List<ArancelMateriaResultado> plan = planMaterias(request.getPlanVersion()).stream()
                    .map(this::toResultado)
                    .toList();
            return response(null, request, request.getPlanVersion(), List.of(), plan, advertencias);
        }

        ArancelAlumno alumno = alumnos.get(0);
        if (alumnos.size() > 1) {
            advertencias.add("Más de un alumno para el documento; se usa el primero (alumno "
                    + alumno.getAlumno() + ")");
        }

        Set<Integer> alumnoIds = alumnos.stream()
                .map(ArancelAlumno::getAlumno)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        List<ArancelCursada> cursadas = cursadaGateway
                .findByAlumnoInAndAnioAcademico(alumnoIds, request.getAnioAcademico()).stream()
                .filter(cursada -> request.getResponsableAcademicaId() == null
                        || Objects.equals(cursada.getResponsableAcademica(), request.getResponsableAcademicaId()))
                .toList();

        Integer planVersion = resolverPlanVersion(request.getPlanVersion(), alumno, cursadas, advertencias);
        List<ArancelPlanMateria> plan = planMaterias(planVersion);

        List<ArancelMateriaResultado> materias = materias(cursadas, advertencias);
        List<ArancelMateriaResultado> planResponse = plan.stream()
                .map(this::toResultado)
                .toList();

        if (cursadas.isEmpty()) {
            advertencias.add("El alumno no tiene materias en el ciclo lectivo indicado");
        }
        if (planResponse.isEmpty()) {
            advertencias.add("No se encontraron materias para el plan " + planVersion);
        }

        return response(alumno, request, planVersion, materias, planResponse, advertencias);
    }

    private Integer resolverPlanVersion(Integer solicitado, ArancelAlumno alumno,
                                        List<ArancelCursada> cursadas, List<String> advertencias) {
        if (solicitado != null) {
            return solicitado;
        }
        if (alumno.getPlanVersion() != null) {
            return alumno.getPlanVersion();
        }
        Set<Integer> planes = cursadas.stream()
                .map(ArancelCursada::getPlanVersion)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (planes.size() > 1) {
            advertencias.add("El alumno tiene más de un plan_version; se usa el menor");
        }
        return planes.stream().min(Integer::compareTo).orElse(null);
    }

    private List<ArancelPlanMateria> planMaterias(Integer planVersion) {
        if (planVersion == null) {
            return List.of();
        }
        List<ArancelPlanMateria> plan = cursadaGateway.findPlanMaterias(planVersion);
        return plan == null ? List.of() : plan;
    }

    private List<ArancelMateriaResultado> materias(List<ArancelCursada> cursadas, List<String> advertencias) {
        Map<String, ArancelMateriaResultado> unicas = new LinkedHashMap<>();
        boolean conOtro = false;
        for (ArancelCursada cursada : cursadas) {
            String periodo = periodo(cursada.getPeriodo());
            if (PERIODO_OTRO.equals(periodo)) {
                conOtro = true;
            }
            String key = cursada.getActividadCodigo() + "|" + cursada.getAnioPlan() + "|" + periodo;
            unicas.putIfAbsent(key, ArancelMateriaResultado.builder()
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

    private ArancelMateriaResultado toResultado(ArancelPlanMateria materia) {
        return ArancelMateriaResultado.builder()
                .materiaId(String.valueOf(materia.getMateriaId()))
                .anioPlan(materia.getAnioPlan())
                .periodo(periodo(materia.getPeriodo()))
                .build();
    }

    private String periodo(String periodo) {
        return periodo == null ? PERIODO_OTRO : periodo;
    }

    private ArancelInputResultado response(ArancelAlumno alumno, ArancelInputConsulta request,
                                           Integer planVersion, List<ArancelMateriaResultado> materias,
                                           List<ArancelMateriaResultado> planMaterias,
                                           List<String> advertencias) {
        return ArancelInputResultado.builder()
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

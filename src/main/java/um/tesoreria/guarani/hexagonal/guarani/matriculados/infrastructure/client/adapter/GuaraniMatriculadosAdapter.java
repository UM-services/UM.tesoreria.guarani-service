package um.tesoreria.guarani.hexagonal.guarani.matriculados.infrastructure.client.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.academicas.responsableAcademica.domain.ports.in.GetAllResponsablesAcademicasUseCase;
import um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacion.domain.ports.in.GetAllUbicacionesUseCase;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.in.GetAlumnosByPropuestaInAndUbicacionUseCase;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.ports.in.GetAniosLectivosUseCase;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.ports.in.GetCursadasByAlumnoInAndAnioAcademicoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.AlumnoMatriculado;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.AspiranteMatriculado;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.CarreraMatriculada;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.MateriaMatriculada;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.PeriodoMateria;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.PlanEstudio;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.ports.out.MatriculadosDataPort;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.domain.ports.in.GetPlanesByPlanVersionInUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.ports.in.GetPropuestaAspirasByAnioAcademicoAndPropuestaInUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.ports.in.GetPropuestasResponsableAcademicaByResponsableAcademicaUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaTipo.domain.ports.in.GetAllPropuestaTiposUseCase;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class GuaraniMatriculadosAdapter implements MatriculadosDataPort {

    private final GetPropuestasResponsableAcademicaByResponsableAcademicaUseCase propuestaResponsableAcademicaUseCase;
    private final GetPropuestaAspirasByAnioAcademicoAndPropuestaInUseCase propuestaAspiraUseCase;
    private final GetAlumnosByPropuestaInAndUbicacionUseCase alumnosUseCase;
    private final GetCursadasByAlumnoInAndAnioAcademicoUseCase cursadaUseCase;
    private final GetAniosLectivosUseCase aniosLectivosUseCase;
    private final GetPlanesByPlanVersionInUseCase planesUseCase;
    private final GetAllPropuestaTiposUseCase propuestaTipoUseCase;
    private final GetAllResponsablesAcademicasUseCase responsablesAcademicasUseCase;
    private final GetAllUbicacionesUseCase ubicacionesUseCase;

    @Override
    public List<CarreraMatriculada> findCarreras(
            Integer responsableAcademicaId, Integer propuestaTipo, Integer propuesta) {
        Map<Integer, String> tipos = new HashMap<>();
        for (var tipo : propuestaTipoUseCase.getAll()) {
            tipos.putIfAbsent(tipo.getPropuestaTipo(), tipo.getDescripcion());
        }
        return propuestaResponsableAcademicaUseCase.getByResponsableAcademica(responsableAcademicaId).stream()
                .map(ra -> ra.getPropuestaRel())
                .filter(Objects::nonNull)
                .filter(p -> propuestaTipo == null || propuestaTipo.equals(p.getPropuestaTipo()))
                .filter(p -> propuesta == null || propuesta.equals(p.getPropuesta()))
                .map(p -> CarreraMatriculada.builder()
                        .propuesta(p.getPropuesta())
                        .nombre(p.getNombre())
                        .propuestaTipo(p.getPropuestaTipo())
                        .propuestaTipoNombre(tipos.get(p.getPropuestaTipo()))
                        .build())
                .toList();
    }

    @Override
    public List<AspiranteMatriculado> findAspirantes(Integer anioAcademico, Collection<Integer> propuestas) {
        if (propuestas == null || propuestas.isEmpty()) {
            return List.of();
        }
        List<AspiranteMatriculado> aspirantes = new java.util.ArrayList<>();
        for (var aspirante : propuestaAspiraUseCase.getByAnioAcademicoAndPropuestaIn(anioAcademico, propuestas)) {
            aspirantes.add(AspiranteMatriculado.builder()
                    .persona(aspirante.getPersona())
                    .propuesta(aspirante.getPropuesta())
                    .situacionAsp(aspirante.getSituacionAsp())
                    .fechaInscripcion(aspirante.getFechaInscripcion())
                    .build());
        }
        return aspirantes;
    }

    @Override
    public List<AlumnoMatriculado> findAlumnos(
            Collection<Integer> propuestas, Integer ubicacionId, boolean incluirPasivos) {
        if (propuestas == null || propuestas.isEmpty()) {
            return List.of();
        }
        List<AlumnoMatriculado> alumnos = new java.util.ArrayList<>();
        for (var alumno : alumnosUseCase.getByPropuestaInAndUbicacion(propuestas, ubicacionId)) {
            if (!incluirPasivos && !"A".equalsIgnoreCase(alumno.getCalidad())) {
                continue;
            }
            var persona = alumno.getPersonaRel();
            var documento = persona == null ? null : persona.getDocumentoPrincipalRel();
            alumnos.add(AlumnoMatriculado.builder()
                    .alumno(alumno.getAlumno())
                    .persona(alumno.getPersona())
                    .propuesta(alumno.getPropuesta())
                    .planVersion(alumno.getPlanVersion())
                    .ubicacion(alumno.getUbicacion())
                    .calidad(alumno.getCalidad())
                    .apellido(persona == null ? null : persona.getApellido())
                    .nombres(persona == null ? null : persona.getNombres())
                    .documento(documento == null ? null : documento.getNroDocumento())
                    .tipoDocumento(documento == null || documento.getTipoDocumentoRel() == null
                            ? null : documento.getTipoDocumentoRel().getDescripcion())
                    .build());
        }
        return alumnos;
    }

    @Override
    public List<MateriaMatriculada> findMaterias(Collection<Integer> alumnos, Integer anioAcademico) {
        if (alumnos == null || alumnos.isEmpty()) {
            return List.of();
        }
        Map<String, MateriaMatriculada> materias = new LinkedHashMap<>();
        for (var cursada : cursadaUseCase.getByAlumnoInAndAnioAcademico(alumnos, anioAcademico)) {
            String clave = cursada.getAlumno() + "|" + cursada.getActividadCodigo() + "|" + cursada.getPeriodoLectivo();
            materias.putIfAbsent(clave, MateriaMatriculada.builder()
                    .alumno(cursada.getAlumno())
                    .materia(cursada.getActividadNombre())
                    .codigo(cursada.getActividadCodigo())
                    .comision(cursada.getComisionNombre())
                    .periodo(toPeriodo(cursada.getPeriodo() == null ? null : cursada.getPeriodo().name()))
                    .periodoNombre(cursada.getPeriodoNombre())
                    .periodoLectivo(cursada.getPeriodoLectivo())
                    .periodoLectivoNombre(cursada.getPeriodoLectivoNombre())
                    .anioPlan(cursada.getAnioPlan())
                    .anioCursada(cursada.getAnioCursada())
                    .estado("A")
                    .fechaInscripcion(cursada.getFechaInscripcion())
                    .build());
        }
        return List.copyOf(materias.values());
    }

    @Override
    public Map<Integer, PlanEstudio> findPlanes(Collection<Integer> planVersions) {
        if (planVersions == null || planVersions.isEmpty()) {
            return Map.of();
        }
        Map<Integer, PlanEstudio> planes = new HashMap<>();
        for (var plan : planesUseCase.getByPlanVersionIn(planVersions)) {
            planes.putIfAbsent(plan.getPlanVersion(), PlanEstudio.builder()
                    .plan(plan.getPlan())
                    .planVersion(plan.getPlanVersion())
                    .propuesta(plan.getPropuesta())
                    .planNombre(plan.getPlanNombre())
                    .versionNombre(plan.getVersionNombre())
                    .build());
        }
        return planes;
    }

    @Override
    public List<Integer> findAniosLectivos() {
        return aniosLectivosUseCase.getAniosLectivos();
    }

    @Override
    public String findResponsableAcademicaNombre(Integer responsableAcademicaId) {
        for (var responsable : responsablesAcademicasUseCase.getAll()) {
            if (Objects.equals(responsable.getResponsableAcademica(), responsableAcademicaId)) {
                return responsable.getNombre();
            }
        }
        return null;
    }

    @Override
    public String findUbicacionNombre(Integer ubicacionId) {
        for (var ubicacion : ubicacionesUseCase.getAll()) {
            if (Objects.equals(ubicacion.getUbicacion(), ubicacionId)) {
                return ubicacion.getNombre();
            }
        }
        return null;
    }

    private PeriodoMateria toPeriodo(String periodo) {
        if (periodo == null) {
            return PeriodoMateria.OTRO;
        }
        return switch (periodo) {
            case "ANUAL" -> PeriodoMateria.ANUAL;
            case "PRIMER_SEMESTRE" -> PeriodoMateria.PRIMER_SEMESTRE;
            case "SEGUNDO_SEMESTRE" -> PeriodoMateria.SEGUNDO_SEMESTRE;
            default -> PeriodoMateria.OTRO;
        };
    }
}

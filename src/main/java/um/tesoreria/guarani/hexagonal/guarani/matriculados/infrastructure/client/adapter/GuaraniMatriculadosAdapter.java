package um.tesoreria.guarani.hexagonal.guarani.matriculados.infrastructure.client.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.academicas.responsableAcademica.application.service.ResponsableAcademicaGuaraniService;
import um.tesoreria.guarani.hexagonal.guarani.academicas.responsableAcademica.domain.model.ResponsableAcademicaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacion.application.service.UbicacionGuaraniService;
import um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacion.domain.model.UbicacionGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.application.service.AlumnoGuaraniService;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.model.PersonaDocumentoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.application.service.CursadaGuaraniService;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.CursadaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.PeriodoCursada;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.*;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.ports.out.MatriculadosDataPort;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.application.service.PlanGuaraniService;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.domain.model.PlanGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.PropuestaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.application.service.PropuestaAspiraGuaraniService;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.PropuestaAspiraGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.application.service.PropuestaResponsableAcademicaGuaraniService;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaTipo.application.service.PropuestaTipoGuaraniService;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaTipo.domain.model.PropuestaTipoGuarani;

import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GuaraniMatriculadosAdapter implements MatriculadosDataPort {

    private final PropuestaResponsableAcademicaGuaraniService propuestaResponsableAcademicaService;
    private final PropuestaAspiraGuaraniService propuestaAspiraService;
    private final AlumnoGuaraniService alumnoService;
    private final CursadaGuaraniService cursadaService;
    private final PlanGuaraniService planService;
    private final PropuestaTipoGuaraniService propuestaTipoService;
    private final ResponsableAcademicaGuaraniService responsableAcademicaService;
    private final UbicacionGuaraniService ubicacionService;

    @Override
    public List<CarreraMatriculada> findCarreras(
            Integer responsableAcademicaId, Integer propuestaTipo, Integer propuesta) {
        Map<Integer, String> tipos = propuestaTipoService.getAllPropuestaTipos().stream()
                .collect(Collectors.toMap(PropuestaTipoGuarani::getPropuestaTipo,
                        PropuestaTipoGuarani::getDescripcion, (a, b) -> a));
        return propuestaResponsableAcademicaService.getByResponsableAcademica(responsableAcademicaId).stream()
                .map(ra -> ra.getPropuestaRel())
                .filter(Objects::nonNull)
                .filter(p -> propuestaTipo == null || propuestaTipo.equals(p.getPropuestaTipo()))
                .filter(p -> propuesta == null || propuesta.equals(p.getPropuesta()))
                .map(p -> toCarrera(p, tipos))
                .toList();
    }

    @Override
    public List<AspiranteMatriculado> findAspirantes(Integer anioAcademico, Collection<Integer> propuestas) {
        if (propuestas == null || propuestas.isEmpty()) {
            return List.of();
        }
        return propuestaAspiraService.getByAnioAcademicoAndPropuestaIn(anioAcademico, propuestas).stream()
                .map(this::toAspirante)
                .toList();
    }

    @Override
    public List<AlumnoMatriculado> findAlumnos(
            Collection<Integer> propuestas, Integer ubicacionId, boolean incluirPasivos) {
        if (propuestas == null || propuestas.isEmpty()) {
            return List.of();
        }
        return alumnoService.getByPropuestaInAndUbicacion(propuestas, ubicacionId).stream()
                .filter(alumno -> incluirPasivos || "A".equalsIgnoreCase(alumno.getCalidad()))
                .map(this::toAlumno)
                .toList();
    }

    @Override
    public List<MateriaMatriculada> findMaterias(Collection<Integer> alumnos, Integer anioAcademico) {
        if (alumnos == null || alumnos.isEmpty()) {
            return List.of();
        }
        Map<String, MateriaMatriculada> materias = new LinkedHashMap<>();
        for (CursadaGuarani cursada : cursadaService.getByAlumnoInAndAnioAcademico(alumnos, anioAcademico)) {
            String clave = cursada.getAlumno() + "|" + cursada.getActividadCodigo() + "|" + cursada.getPeriodoLectivo();
            materias.putIfAbsent(clave, toMateria(cursada));
        }
        return List.copyOf(materias.values());
    }

    @Override
    public Map<Integer, PlanEstudio> findPlanes(Collection<Integer> planVersions) {
        if (planVersions == null || planVersions.isEmpty()) {
            return Map.of();
        }
        return planService.getByPlanVersionIn(planVersions).stream()
                .collect(Collectors.toMap(PlanGuarani::getPlanVersion, this::toPlan, (a, b) -> a));
    }

    @Override
    public List<Integer> findAniosLectivos() {
        return cursadaService.getAniosLectivos();
    }

    @Override
    public String findResponsableAcademicaNombre(Integer responsableAcademicaId) {
        return responsableAcademicaService.getAllResponsablesAcademicas().stream()
                .filter(ra -> Objects.equals(ra.getResponsableAcademica(), responsableAcademicaId))
                .map(ResponsableAcademicaGuarani::getNombre)
                .findFirst()
                .orElse(null);
    }

    @Override
    public String findUbicacionNombre(Integer ubicacionId) {
        return ubicacionService.getAllUbicaciones().stream()
                .filter(u -> Objects.equals(u.getUbicacion(), ubicacionId))
                .map(UbicacionGuarani::getNombre)
                .findFirst()
                .orElse(null);
    }

    private CarreraMatriculada toCarrera(PropuestaGuarani propuesta, Map<Integer, String> tipos) {
        return CarreraMatriculada.builder()
                .propuesta(propuesta.getPropuesta())
                .nombre(propuesta.getNombre())
                .propuestaTipo(propuesta.getPropuestaTipo())
                .propuestaTipoNombre(tipos.get(propuesta.getPropuestaTipo()))
                .build();
    }

    private AspiranteMatriculado toAspirante(PropuestaAspiraGuarani aspirante) {
        return AspiranteMatriculado.builder()
                .persona(aspirante.getPersona())
                .propuesta(aspirante.getPropuesta())
                .situacionAsp(aspirante.getSituacionAsp())
                .fechaInscripcion(aspirante.getFechaInscripcion())
                .build();
    }

    private AlumnoMatriculado toAlumno(AlumnoGuarani alumno) {
        PersonaGuarani persona = alumno.getPersonaRel();
        PersonaDocumentoGuarani documento = persona == null ? null : persona.getDocumentoPrincipalRel();
        return AlumnoMatriculado.builder()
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
                .build();
    }

    private MateriaMatriculada toMateria(CursadaGuarani cursada) {
        return MateriaMatriculada.builder()
                .alumno(cursada.getAlumno())
                .materia(cursada.getActividadNombre())
                .codigo(cursada.getActividadCodigo())
                .comision(cursada.getComisionNombre())
                .periodo(toPeriodo(cursada.getPeriodo()))
                .periodoNombre(cursada.getPeriodoNombre())
                .periodoLectivo(cursada.getPeriodoLectivo())
                .periodoLectivoNombre(cursada.getPeriodoLectivoNombre())
                .anioPlan(cursada.getAnioPlan())
                .anioCursada(cursada.getAnioCursada())
                .estado("A")
                .fechaInscripcion(cursada.getFechaInscripcion())
                .build();
    }

    private PlanEstudio toPlan(PlanGuarani plan) {
        return PlanEstudio.builder()
                .plan(plan.getPlan())
                .planVersion(plan.getPlanVersion())
                .propuesta(plan.getPropuesta())
                .planNombre(plan.getPlanNombre())
                .versionNombre(plan.getVersionNombre())
                .build();
    }

    private PeriodoMateria toPeriodo(PeriodoCursada periodo) {
        if (periodo == null) {
            return PeriodoMateria.OTRO;
        }
        return switch (periodo) {
            case ANUAL -> PeriodoMateria.ANUAL;
            case PRIMER_SEMESTRE -> PeriodoMateria.PRIMER_SEMESTRE;
            case SEGUNDO_SEMESTRE -> PeriodoMateria.SEGUNDO_SEMESTRE;
            case OTRO -> PeriodoMateria.OTRO;
        };
    }
}

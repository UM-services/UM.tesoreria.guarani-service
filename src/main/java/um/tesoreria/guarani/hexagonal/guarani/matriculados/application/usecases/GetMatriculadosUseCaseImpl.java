package um.tesoreria.guarani.hexagonal.guarani.matriculados.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.application.exception.MatriculadosException;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.*;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.ports.in.GetMatriculadosUseCase;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.ports.out.MatriculadosDataPort;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GetMatriculadosUseCaseImpl implements GetMatriculadosUseCase {

    private final MatriculadosDataPort port;

    private record Clave(Integer persona, Integer propuesta) {
    }

    @Override
    public MatriculadosResultado getMatriculados(MatriculadosFiltro filtro) {
        if (filtro == null
                || filtro.getResponsableAcademicaId() == null
                || filtro.getUbicacionId() == null
                || filtro.getAnioAcademico() == null) {
            throw new MatriculadosException("Facultad, sede y ciclo lectivo son obligatorios");
        }

        List<CarreraMatriculada> carreras = port.findCarreras(
                filtro.getResponsableAcademicaId(), filtro.getPropuestaTipo(), filtro.getPropuesta());
        List<Integer> propuestas = carreras.stream()
                .map(CarreraMatriculada::getPropuesta)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        Map<Clave, AspiranteMatriculado> aspirantes = new HashMap<>();
        for (AspiranteMatriculado aspirante : port.findAspirantes(filtro.getAnioAcademico(), propuestas)) {
            aspirantes.merge(new Clave(aspirante.getPersona(), aspirante.getPropuesta()), aspirante,
                    this::preferirAspirante);
        }

        List<AlumnoMatriculado> alumnos = port.findAlumnos(
                propuestas, filtro.getUbicacionId(), Boolean.TRUE.equals(filtro.getIncluirPasivos()));
        List<Integer> alumnoIds = alumnos.stream()
                .map(AlumnoMatriculado::getAlumno)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        Map<Integer, List<MateriaMatriculada>> materiasPorAlumno = port.findMaterias(
                        alumnoIds, filtro.getAnioAcademico()).stream()
                .collect(Collectors.groupingBy(MateriaMatriculada::getAlumno));

        List<Integer> planVersions = alumnos.stream()
                .map(AlumnoMatriculado::getPlanVersion)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Integer, PlanEstudio> planes = port.findPlanes(planVersions);

        Map<Integer, CarreraMatriculada> carrerasPorPropuesta = carreras.stream()
                .collect(Collectors.toMap(CarreraMatriculada::getPropuesta, carrera -> carrera, (a, b) -> a));

        String ubicacionNombre = port.findUbicacionNombre(filtro.getUbicacionId());
        List<Matriculado> matriculados = alumnos.stream()
                .map(alumno -> toMatriculado(alumno, aspirantes, materiasPorAlumno, planes,
                        carrerasPorPropuesta, ubicacionNombre))
                .filter(Objects::nonNull)
                .sorted(Comparator
                        .comparing(Matriculado::getApellido, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                        .thenComparing(Matriculado::getNombres, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                        .thenComparing(Matriculado::getPropuesta, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        return MatriculadosResultado.builder()
                .responsableAcademicaId(filtro.getResponsableAcademicaId())
                .responsableAcademicaNombre(port.findResponsableAcademicaNombre(filtro.getResponsableAcademicaId()))
                .ubicacionId(filtro.getUbicacionId())
                .ubicacionNombre(ubicacionNombre)
                .anioAcademico(filtro.getAnioAcademico())
                .alumnos(matriculados)
                .build();
    }

    private Matriculado toMatriculado(
            AlumnoMatriculado alumno,
            Map<Clave, AspiranteMatriculado> aspirantes,
            Map<Integer, List<MateriaMatriculada>> materiasPorAlumno,
            Map<Integer, PlanEstudio> planes,
            Map<Integer, CarreraMatriculada> carrerasPorPropuesta,
            String ubicacionNombre) {
        AspiranteMatriculado aspirante = aspirantes.get(new Clave(alumno.getPersona(), alumno.getPropuesta()));
        if (aspirante != null && esRechazo(aspirante.getSituacionAsp())) {
            return null;
        }
        List<MateriaMatriculada> materias = materiasPorAlumno
                .getOrDefault(alumno.getAlumno(), List.of()).stream()
                .sorted(Comparator
                        .comparing(MateriaMatriculada::getPeriodo, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(MateriaMatriculada::getMateria, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();

        if (aspirante == null && materias.isEmpty()) {
            return null;
        }

        CarreraMatriculada carrera = carrerasPorPropuesta.get(alumno.getPropuesta());
        PlanEstudio plan = planes.get(alumno.getPlanVersion());
        return Matriculado.builder()
                .persona(alumno.getPersona())
                .documento(alumno.getDocumento())
                .tipoDocumento(alumno.getTipoDocumento())
                .apellido(alumno.getApellido())
                .nombres(alumno.getNombres())
                .alumno(alumno.getAlumno())
                .propuesta(alumno.getPropuesta())
                .propuestaNombre(carrera == null ? null : carrera.getNombre())
                .propuestaTipo(carrera == null ? null : carrera.getPropuestaTipo())
                .propuestaTipoNombre(carrera == null ? null : carrera.getPropuestaTipoNombre())
                .plan(plan == null ? null : plan.getPlan())
                .planVersion(alumno.getPlanVersion())
                .planNombre(plan == null ? null : plan.getPlanNombre())
                .planVersionNombre(plan == null ? null : plan.getVersionNombre())
                .ubicacion(alumno.getUbicacion())
                .sede(ubicacionNombre)
                .calidad(alumno.getCalidad())
                .situacionAsp(aspirante == null ? null : aspirante.getSituacionAsp())
                .fechaInscripcion(aspirante == null ? null : aspirante.getFechaInscripcion())
                .estado(estado(alumno.getCalidad(), aspirante == null ? null : aspirante.getSituacionAsp(),
                        materias.size()))
                .cantidadMaterias(materias.size())
                .materias(materias)
                .build();
    }

    private AspiranteMatriculado preferirAspirante(AspiranteMatriculado actual, AspiranteMatriculado nuevo) {
        boolean actualAceptada = Integer.valueOf(2).equals(actual.getSituacionAsp());
        boolean nuevaAceptada = Integer.valueOf(2).equals(nuevo.getSituacionAsp());
        if (actualAceptada != nuevaAceptada) {
            return nuevaAceptada ? nuevo : actual;
        }
        LocalDate actualFecha = actual.getFechaInscripcion();
        LocalDate nuevaFecha = nuevo.getFechaInscripcion();
        if (actualFecha == null) {
            return nuevo;
        }
        if (nuevaFecha == null) {
            return actual;
        }
        return nuevaFecha.isAfter(actualFecha) ? nuevo : actual;
    }

    private EstadoMatriculado estado(String calidad, Integer situacionAsp, int cantidadMaterias) {
        if (esRechazo(situacionAsp)) {
            return EstadoMatriculado.RECHAZADO;
        }
        if ("P".equalsIgnoreCase(calidad)) {
            return EstadoMatriculado.PASIVO;
        }
        if (cantidadMaterias > 0) {
            return EstadoMatriculado.MATRICULADO;
        }
        if (Integer.valueOf(2).equals(situacionAsp)) {
            return EstadoMatriculado.MATRICULADO_SIN_MATERIAS;
        }
        return EstadoMatriculado.ASPIRANTE;
    }

    private boolean esRechazo(Integer situacionAsp) {
        return situacionAsp != null
                && (situacionAsp == 5 || situacionAsp == 6 || situacionAsp == 7);
    }
}

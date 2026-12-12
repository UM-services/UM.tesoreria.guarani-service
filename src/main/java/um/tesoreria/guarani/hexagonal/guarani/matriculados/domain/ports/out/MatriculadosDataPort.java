package um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.ports.out;

import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.*;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface MatriculadosDataPort {

    List<CarreraMatriculada> findCarreras(Integer responsableAcademicaId, Integer propuestaTipo, Integer propuesta);

    List<AspiranteMatriculado> findAspirantes(Integer anioAcademico, Collection<Integer> propuestas);

    List<AlumnoMatriculado> findAlumnos(Collection<Integer> propuestas, Integer ubicacionId, boolean incluirPasivos);

    List<MateriaMatriculada> findMaterias(Collection<Integer> alumnos, Integer anioAcademico);

    Map<Integer, PlanEstudio> findPlanes(Collection<Integer> planVersions);

    List<Integer> findAniosLectivos();

    String findResponsableAcademicaNombre(Integer responsableAcademicaId);

    String findUbicacionNombre(Integer ubicacionId);
}

package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;

import java.util.Collection;
import java.util.List;

public interface GetAlumnosByPropuestaInAndUbicacionUseCase {
    List<AlumnoGuarani> getByPropuestaInAndUbicacion(Collection<Integer> propuestas, Integer ubicacion);
}

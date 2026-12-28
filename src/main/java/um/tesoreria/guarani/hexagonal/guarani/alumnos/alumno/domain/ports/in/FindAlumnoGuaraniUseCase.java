package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;

import java.util.Optional;

public interface FindAlumnoGuaraniUseCase {
    Optional<AlumnoGuarani> findByAlumnoId(Integer alumnoId);
}

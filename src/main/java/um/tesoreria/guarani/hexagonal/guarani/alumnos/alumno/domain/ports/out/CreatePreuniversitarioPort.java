package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.out;

import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.CreatePersonalesResult;

import java.util.Optional;

public interface CreatePreuniversitarioPort {
    Optional<AlumnoGuarani> createPreuniversitario(CreatePersonalesResult personales);
}

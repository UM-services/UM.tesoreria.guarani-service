package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.out;

import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.CreatePersonalesResult;

public interface CreatePersonalesPort {

    CreatePersonalesResult createPersonales(AlumnoGuarani alumno);
}

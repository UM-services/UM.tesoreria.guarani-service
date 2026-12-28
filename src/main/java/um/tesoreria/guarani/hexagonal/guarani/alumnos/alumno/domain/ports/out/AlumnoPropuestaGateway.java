package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.out;

import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPropuesta;

import java.util.Optional;

public interface AlumnoPropuestaGateway {
    Optional<AlumnoPropuesta> findByPropuestaId(Integer propuestaId);
}

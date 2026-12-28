package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.PropuestaGuarani;

import java.util.Optional;

public interface FindPropuestaGuaraniUseCase {
    Optional<PropuestaGuarani> findByPropuestaId(Integer propuestaId);
}

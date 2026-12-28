package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.PropuestaAspiraResumen;

import java.util.Collection;
import java.util.List;

public interface FindPropuestaAspiraResumenByPropuestaInUseCase {
    List<PropuestaAspiraResumen> findByPropuestaIn(Collection<Integer> propuestas);
}

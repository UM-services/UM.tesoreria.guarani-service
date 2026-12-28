package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.PropuestaAspiraResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.ports.in.FindPropuestaAspiraResumenByPropuestaInUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.ports.out.PropuestaAspiraGuaraniRepository;

import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class FindPropuestaAspiraResumenByPropuestaInUseCaseImpl implements FindPropuestaAspiraResumenByPropuestaInUseCase {

    private final PropuestaAspiraGuaraniRepository repository;

    @Override
    public List<PropuestaAspiraResumen> findByPropuestaIn(Collection<Integer> propuestas) {
        if (propuestas == null || propuestas.isEmpty()) {
            return List.of();
        }
        return repository.findAllResumenByPropuestaIn(propuestas);
    }
}

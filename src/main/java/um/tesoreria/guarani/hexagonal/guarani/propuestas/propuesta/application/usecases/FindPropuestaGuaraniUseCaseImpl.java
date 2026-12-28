package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.PropuestaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.ports.in.FindPropuestaGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.ports.out.PropuestaGuaraniRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FindPropuestaGuaraniUseCaseImpl implements FindPropuestaGuaraniUseCase {

    private final PropuestaGuaraniRepository repository;

    @Override
    public Optional<PropuestaGuarani> findByPropuestaId(Integer propuestaId) {
        return repository.findByPropuestaId(propuestaId);
    }
}

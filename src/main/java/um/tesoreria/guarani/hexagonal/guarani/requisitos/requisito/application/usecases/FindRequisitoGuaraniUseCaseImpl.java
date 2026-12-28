package um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.domain.model.RequisitoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.domain.ports.in.FindRequisitoGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.domain.ports.out.RequisitoGuaraniRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FindRequisitoGuaraniUseCaseImpl implements FindRequisitoGuaraniUseCase {

    private final RequisitoGuaraniRepository repository;

    @Override
    public Optional<RequisitoGuarani> findByRequisitoId(Integer requisitoId) {
        return repository.findByRequisitoId(requisitoId);
    }
}

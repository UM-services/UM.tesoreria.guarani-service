package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.model.MorosoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.in.GetAllMorososGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.out.MorosoGuaraniRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetAllMorososGuaraniUseCaseImpl implements GetAllMorososGuaraniUseCase {

    private final MorosoGuaraniRepository repository;

    @Override
    public List<MorosoGuarani> getAll() {
        return repository.findAll();
    }
}

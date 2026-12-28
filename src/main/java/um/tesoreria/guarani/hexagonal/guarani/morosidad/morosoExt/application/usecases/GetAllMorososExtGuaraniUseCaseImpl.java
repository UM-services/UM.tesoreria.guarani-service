package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.model.MorosoExtGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.in.GetAllMorososExtGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.out.MorosoExtGuaraniRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetAllMorososExtGuaraniUseCaseImpl implements GetAllMorososExtGuaraniUseCase {

    private final MorosoExtGuaraniRepository repository;

    @Override
    public List<MorosoExtGuarani> getAll() {
        return repository.findAll();
    }
}

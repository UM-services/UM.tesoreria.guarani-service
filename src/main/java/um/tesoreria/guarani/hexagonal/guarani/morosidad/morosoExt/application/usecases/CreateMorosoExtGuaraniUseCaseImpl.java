package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.exception.MorosoExtGuaraniConflictException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.model.MorosoExtGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.in.CreateMorosoExtGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.out.MorosoExtGuaraniRepository;

@Component
@RequiredArgsConstructor
public class CreateMorosoExtGuaraniUseCaseImpl implements CreateMorosoExtGuaraniUseCase {

    private final MorosoExtGuaraniRepository repository;

    @Override
    public MorosoExtGuarani create(MorosoExtGuarani morosoExt) {
        if (repository.findById(morosoExt.getIdMorosoExt(), morosoExt.getTipoDeuda()).isPresent()) {
            throw new MorosoExtGuaraniConflictException(morosoExt.getIdMorosoExt(), morosoExt.getTipoDeuda());
        }
        return repository.save(morosoExt);
    }
}

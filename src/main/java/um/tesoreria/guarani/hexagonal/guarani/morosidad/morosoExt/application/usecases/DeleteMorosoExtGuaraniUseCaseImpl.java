package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.exception.MorosoExtGuaraniException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.in.DeleteMorosoExtGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.out.MorosoExtGuaraniRepository;

@Component
@RequiredArgsConstructor
public class DeleteMorosoExtGuaraniUseCaseImpl implements DeleteMorosoExtGuaraniUseCase {

    private final MorosoExtGuaraniRepository repository;

    @Override
    public void delete(Integer idMorosoExt, Short tipoDeuda) {
        if (repository.findById(idMorosoExt, tipoDeuda).isEmpty()) {
            throw new MorosoExtGuaraniException(idMorosoExt, tipoDeuda);
        }
        repository.deleteById(idMorosoExt, tipoDeuda);
    }
}

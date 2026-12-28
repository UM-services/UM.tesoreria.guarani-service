package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.exception.MorosoExtGuaraniException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.model.MorosoExtGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.in.GetMorosoExtGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.out.MorosoExtGuaraniRepository;

@Component
@RequiredArgsConstructor
public class GetMorosoExtGuaraniUseCaseImpl implements GetMorosoExtGuaraniUseCase {

    private final MorosoExtGuaraniRepository repository;

    @Override
    public MorosoExtGuarani getById(Integer idMorosoExt, Short tipoDeuda) {
        return repository.findById(idMorosoExt, tipoDeuda)
                .orElseThrow(() -> new MorosoExtGuaraniException(idMorosoExt, tipoDeuda));
    }
}

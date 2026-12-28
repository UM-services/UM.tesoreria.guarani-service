package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.exception.MorosoExtGuaraniException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.model.MorosoExtGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.in.UpdateMorosoExtGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.out.MorosoExtGuaraniRepository;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class UpdateMorosoExtGuaraniUseCaseImpl implements UpdateMorosoExtGuaraniUseCase {

    private final MorosoExtGuaraniRepository repository;

    @Override
    public MorosoExtGuarani update(Integer idMorosoExt, Short tipoDeuda, BigDecimal deuda) {
        MorosoExtGuarani existing = repository.findById(idMorosoExt, tipoDeuda)
                .orElseThrow(() -> new MorosoExtGuaraniException(idMorosoExt, tipoDeuda));
        existing.setDeuda(deuda);
        return repository.save(existing);
    }
}

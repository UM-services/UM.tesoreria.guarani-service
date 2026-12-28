package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.exception.MorosoGuaraniException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.model.MorosoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.in.GetMorosoGuaraniByNroTransaccionUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.out.MorosoGuaraniRepository;

@Component
@RequiredArgsConstructor
public class GetMorosoGuaraniByNroTransaccionUseCaseImpl implements GetMorosoGuaraniByNroTransaccionUseCase {

    private final MorosoGuaraniRepository repository;

    @Override
    public MorosoGuarani getByNroTransaccion(Integer nroTransaccion) {
        return repository.findByNroTransaccion(nroTransaccion)
                .orElseThrow(() -> new MorosoGuaraniException(
                        "Could not find moroso with nroTransaccion: " + nroTransaccion));
    }
}

package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.exception.MorosoGuaraniException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.model.MorosoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.in.GetMorosoGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.out.MorosoGuaraniRepository;

@Component
@RequiredArgsConstructor
public class GetMorosoGuaraniUseCaseImpl implements GetMorosoGuaraniUseCase {

    private final MorosoGuaraniRepository repository;

    @Override
    public MorosoGuarani getById(Integer idMoroso) {
        return repository.findById(idMoroso)
                .orElseThrow(() -> new MorosoGuaraniException(idMoroso));
    }
}

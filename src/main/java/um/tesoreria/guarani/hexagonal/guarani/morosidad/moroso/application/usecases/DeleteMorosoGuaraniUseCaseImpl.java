package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.exception.MorosoGuaraniException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.in.DeleteMorosoGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.out.MorosoGuaraniRepository;

@Component
@RequiredArgsConstructor
public class DeleteMorosoGuaraniUseCaseImpl implements DeleteMorosoGuaraniUseCase {

    private final MorosoGuaraniRepository repository;

    @Override
    public void delete(Integer idMoroso) {
        if (repository.findById(idMoroso).isEmpty()) {
            throw new MorosoGuaraniException(idMoroso);
        }
        repository.deleteById(idMoroso);
    }
}

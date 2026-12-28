package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.exception.MorosoGuaraniConflictException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.exception.MorosoGuaraniException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.model.MorosoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.in.UpdateMorosoGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.out.MorosoGuaraniRepository;

import java.util.Objects;

@Component
@RequiredArgsConstructor
public class UpdateMorosoGuaraniUseCaseImpl implements UpdateMorosoGuaraniUseCase {

    private final MorosoGuaraniRepository repository;

    @Override
    public MorosoGuarani update(Integer idMoroso, MorosoGuarani moroso) {
        MorosoGuarani existing = repository.findById(idMoroso)
                .orElseThrow(() -> new MorosoGuaraniException(idMoroso));

        if (moroso.getNroTransaccion() != null
                && !Objects.equals(existing.getNroTransaccion(), moroso.getNroTransaccion())) {
            repository.findByNroTransaccion(moroso.getNroTransaccion())
                    .filter(other -> !Objects.equals(other.getIdMoroso(), idMoroso))
                    .ifPresent(other -> {
                        throw new MorosoGuaraniConflictException(
                                "Ya existe un moroso con nroTransaccion: " + other.getNroTransaccion());
                    });
            existing.setNroTransaccion(moroso.getNroTransaccion());
        }
        if (moroso.getAlumno() != null) {
            existing.setAlumno(moroso.getAlumno());
        }
        if (moroso.getFecha() != null) {
            existing.setFecha(moroso.getFecha());
        }
        return repository.save(existing);
    }
}

package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.exception.MorosoGuaraniConflictException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.model.MorosoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.in.CreateMorosoGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.out.MorosoGuaraniRepository;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class CreateMorosoGuaraniUseCaseImpl implements CreateMorosoGuaraniUseCase {

    private final MorosoGuaraniRepository repository;

    @Override
    public MorosoGuarani create(MorosoGuarani moroso) {
        if (repository.findByNroTransaccion(moroso.getNroTransaccion()).isPresent()) {
            throw new MorosoGuaraniConflictException(
                    "Ya existe un moroso con nroTransaccion: " + moroso.getNroTransaccion());
        }
        MorosoGuarani toSave = MorosoGuarani.builder()
                .alumno(moroso.getAlumno())
                .nroTransaccion(moroso.getNroTransaccion())
                .fecha(moroso.getFecha() != null ? moroso.getFecha() : LocalDate.now())
                .build();
        return repository.save(toSave);
    }
}

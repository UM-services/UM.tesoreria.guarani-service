package um.tesoreria.guarani.hexagonal.guarani.morosidad.infrastructure.client.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.application.exception.MorosidadConflictoException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.model.MorosidadMoroso;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.ports.out.MorosidadMorosoGateway;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.in.CreateMorosoGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.in.DeleteMorosoGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.in.GetMorososGuaraniByAlumnoUseCase;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MorosidadMorosoAdapter implements MorosidadMorosoGateway {

    private final GetMorososGuaraniByAlumnoUseCase getMorososByAlumnoUseCase;
    private final CreateMorosoGuaraniUseCase createMorosoUseCase;
    private final DeleteMorosoGuaraniUseCase deleteMorosoUseCase;

    @Override
    public List<MorosidadMoroso> findByAlumno(Integer alumno) {
        List<MorosidadMoroso> morosos = new ArrayList<>();
        for (var moroso : getMorososByAlumnoUseCase.getByAlumno(alumno)) {
            morosos.add(MorosidadMoroso.builder()
                    .idMoroso(moroso.getIdMoroso())
                    .alumno(moroso.getAlumno())
                    .nroTransaccion(moroso.getNroTransaccion())
                    .fecha(moroso.getFecha())
                    .build());
        }
        return morosos;
    }

    @Override
    public MorosidadMoroso create(Integer alumno, Integer nroTransaccion, LocalDate fecha) {
        try {
            var moroso = createMorosoUseCase.create(alumno, nroTransaccion, fecha);
            return MorosidadMoroso.builder()
                    .idMoroso(moroso.getIdMoroso())
                    .alumno(moroso.getAlumno())
                    .nroTransaccion(moroso.getNroTransaccion())
                    .fecha(moroso.getFecha())
                    .build();
        } catch (DataIntegrityViolationException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new MorosidadConflictoException(e.getMessage());
        }
    }

    @Override
    public void delete(Integer idMoroso) {
        deleteMorosoUseCase.delete(idMoroso);
    }
}

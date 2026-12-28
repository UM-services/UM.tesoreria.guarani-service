package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.model.MorosoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.in.*;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MorosoGuaraniService {

    private final GetMorosoGuaraniUseCase getMorosoGuaraniUseCase;
    private final GetAllMorososGuaraniUseCase getAllMorososGuaraniUseCase;
    private final GetMorososGuaraniByAlumnoUseCase getMorososGuaraniByAlumnoUseCase;
    private final GetMorosoGuaraniByNroTransaccionUseCase getMorosoGuaraniByNroTransaccionUseCase;
    private final CreateMorosoGuaraniUseCase createMorosoGuaraniUseCase;
    private final UpdateMorosoGuaraniUseCase updateMorosoGuaraniUseCase;
    private final DeleteMorosoGuaraniUseCase deleteMorosoGuaraniUseCase;

    public MorosoGuarani getById(Integer idMoroso) {
        return getMorosoGuaraniUseCase.getById(idMoroso);
    }

    public List<MorosoGuarani> getAll() {
        return getAllMorososGuaraniUseCase.getAll();
    }

    public List<MorosoGuarani> getByAlumno(Integer alumno) {
        return getMorososGuaraniByAlumnoUseCase.getByAlumno(alumno);
    }

    public MorosoGuarani getByNroTransaccion(Integer nroTransaccion) {
        return getMorosoGuaraniByNroTransaccionUseCase.getByNroTransaccion(nroTransaccion);
    }

    public MorosoGuarani create(MorosoGuarani moroso) {
        return createMorosoGuaraniUseCase.create(moroso);
    }

    public MorosoGuarani update(Integer idMoroso, MorosoGuarani moroso) {
        return updateMorosoGuaraniUseCase.update(idMoroso, moroso);
    }

    public void delete(Integer idMoroso) {
        deleteMorosoGuaraniUseCase.delete(idMoroso);
    }
}

package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.model.MorosoExtGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.in.*;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MorosoExtGuaraniService {

    private final GetMorosoExtGuaraniUseCase getMorosoExtGuaraniUseCase;
    private final GetAllMorososExtGuaraniUseCase getAllMorososExtGuaraniUseCase;
    private final GetMorososExtGuaraniByIdMorosoUseCase getMorososExtGuaraniByIdMorosoUseCase;
    private final CreateMorosoExtGuaraniUseCase createMorosoExtGuaraniUseCase;
    private final UpdateMorosoExtGuaraniUseCase updateMorosoExtGuaraniUseCase;
    private final DeleteMorosoExtGuaraniUseCase deleteMorosoExtGuaraniUseCase;

    public MorosoExtGuarani getById(Integer idMorosoExt, Short tipoDeuda) {
        return getMorosoExtGuaraniUseCase.getById(idMorosoExt, tipoDeuda);
    }

    public List<MorosoExtGuarani> getAll() {
        return getAllMorososExtGuaraniUseCase.getAll();
    }

    public List<MorosoExtGuarani> getByIdMoroso(Integer idMorosoExt) {
        return getMorososExtGuaraniByIdMorosoUseCase.getByIdMoroso(idMorosoExt);
    }

    public MorosoExtGuarani create(MorosoExtGuarani morosoExt) {
        return createMorosoExtGuaraniUseCase.create(morosoExt);
    }

    public MorosoExtGuarani update(Integer idMorosoExt, Short tipoDeuda, BigDecimal deuda) {
        return updateMorosoExtGuaraniUseCase.update(idMorosoExt, tipoDeuda, deuda);
    }

    public void delete(Integer idMorosoExt, Short tipoDeuda) {
        deleteMorosoExtGuaraniUseCase.delete(idMorosoExt, tipoDeuda);
    }
}

package um.tesoreria.guarani.hexagonal.guarani.morosidad.infrastructure.client.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.application.exception.MorosidadConflictoException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.model.MorosidadExtension;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.ports.out.MorosidadExtensionGateway;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.in.CreateMorosoExtGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.in.DeleteMorosoExtGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.in.GetMorososExtGuaraniByIdMorosoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.in.UpdateMorosoExtGuaraniUseCase;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MorosidadExtensionAdapter implements MorosidadExtensionGateway {

    private final GetMorososExtGuaraniByIdMorosoUseCase getExtensionsUseCase;
    private final CreateMorosoExtGuaraniUseCase createExtensionUseCase;
    private final UpdateMorosoExtGuaraniUseCase updateExtensionUseCase;
    private final DeleteMorosoExtGuaraniUseCase deleteExtensionUseCase;

    @Override
    public List<MorosidadExtension> findByIdMoroso(Integer idMoroso) {
        List<MorosidadExtension> extensiones = new ArrayList<>();
        for (var extension : getExtensionsUseCase.getByIdMoroso(idMoroso)) {
            extensiones.add(MorosidadExtension.builder()
                    .tipoDeuda(extension.getTipoDeuda())
                    .deuda(extension.getDeuda())
                    .build());
        }
        return extensiones;
    }

    @Override
    public void create(Integer idMoroso, Short tipoDeuda, BigDecimal deuda) {
        try {
            createExtensionUseCase.create(idMoroso, tipoDeuda, deuda);
        } catch (DataIntegrityViolationException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new MorosidadConflictoException(e.getMessage());
        }
    }

    @Override
    public void update(Integer idMoroso, Short tipoDeuda, BigDecimal deuda) {
        updateExtensionUseCase.update(idMoroso, tipoDeuda, deuda);
    }

    @Override
    public void delete(Integer idMoroso, Short tipoDeuda) {
        deleteExtensionUseCase.delete(idMoroso, tipoDeuda);
    }
}

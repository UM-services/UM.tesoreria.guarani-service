package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.model.MorosoExtGuarani;

import java.math.BigDecimal;

public interface CreateMorosoExtGuaraniUseCase {

    MorosoExtGuarani create(MorosoExtGuarani morosoExt);

    default MorosoExtGuarani create(Integer idMorosoExt, Short tipoDeuda, BigDecimal deuda) {
        return create(MorosoExtGuarani.builder()
                .idMorosoExt(idMorosoExt)
                .tipoDeuda(tipoDeuda)
                .deuda(deuda)
                .build());
    }
}

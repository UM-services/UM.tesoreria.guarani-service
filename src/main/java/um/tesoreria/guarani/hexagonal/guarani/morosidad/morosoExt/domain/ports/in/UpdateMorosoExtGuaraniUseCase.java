package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.model.MorosoExtGuarani;

import java.math.BigDecimal;

public interface UpdateMorosoExtGuaraniUseCase {

    MorosoExtGuarani update(Integer idMorosoExt, Short tipoDeuda, BigDecimal deuda);
}

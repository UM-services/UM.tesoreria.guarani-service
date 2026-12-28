package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.model.MorosoGuarani;

public interface GetMorosoGuaraniByNroTransaccionUseCase {

    MorosoGuarani getByNroTransaccion(Integer nroTransaccion);
}

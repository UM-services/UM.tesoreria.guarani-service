package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.model.MorosoExtGuarani;

public interface GetMorosoExtGuaraniUseCase {

    MorosoExtGuarani getById(Integer idMorosoExt, Short tipoDeuda);
}

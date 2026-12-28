package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.model.MorosoExtGuarani;

import java.util.List;

public interface GetMorososExtGuaraniByIdMorosoUseCase {

    List<MorosoExtGuarani> getByIdMoroso(Integer idMorosoExt);
}

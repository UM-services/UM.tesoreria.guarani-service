package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.model.MorosoGuarani;

public interface UpdateMorosoGuaraniUseCase {

    MorosoGuarani update(Integer idMoroso, MorosoGuarani moroso);
}

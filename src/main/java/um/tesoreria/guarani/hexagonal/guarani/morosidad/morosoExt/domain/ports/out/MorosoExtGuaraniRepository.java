package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.out;

import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.model.MorosoExtGuarani;

import java.util.List;
import java.util.Optional;

public interface MorosoExtGuaraniRepository {

    Optional<MorosoExtGuarani> findById(Integer idMorosoExt, Short tipoDeuda);

    List<MorosoExtGuarani> findAll();

    List<MorosoExtGuarani> findAllByIdMorosoExt(Integer idMorosoExt);

    MorosoExtGuarani save(MorosoExtGuarani morosoExt);

    void deleteById(Integer idMorosoExt, Short tipoDeuda);
}

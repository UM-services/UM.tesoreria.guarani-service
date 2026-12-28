package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.out;

import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.model.MorosoGuarani;

import java.util.List;
import java.util.Optional;

public interface MorosoGuaraniRepository {

    Optional<MorosoGuarani> findById(Integer idMoroso);

    List<MorosoGuarani> findAll();

    List<MorosoGuarani> findAllByAlumno(Integer alumno);

    Optional<MorosoGuarani> findByNroTransaccion(Integer nroTransaccion);

    MorosoGuarani save(MorosoGuarani moroso);

    void deleteById(Integer idMoroso);
}

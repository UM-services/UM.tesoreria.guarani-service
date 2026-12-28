package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.persistence.entity.MorosoExtGuaraniEntity;

import java.util.List;

@Repository
public interface JpaMorosoExtGuaraniRepository
        extends JpaRepository<MorosoExtGuaraniEntity, MorosoExtGuaraniEntity.CompositeId> {

    List<MorosoExtGuaraniEntity> findAllByIdMorosoExtOrderByTipoDeudaAsc(Integer idMorosoExt);
}

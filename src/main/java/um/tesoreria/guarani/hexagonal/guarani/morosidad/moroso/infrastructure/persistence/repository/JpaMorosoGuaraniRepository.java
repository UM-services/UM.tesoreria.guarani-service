package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.persistence.entity.MorosoGuaraniEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaMorosoGuaraniRepository extends JpaRepository<MorosoGuaraniEntity, Integer> {

    List<MorosoGuaraniEntity> findAllByAlumnoOrderByIdMorosoAsc(Integer alumno);

    Optional<MorosoGuaraniEntity> findByNroTransaccion(Integer nroTransaccion);
}

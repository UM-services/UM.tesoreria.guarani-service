package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.infrastructure.persistence.entity.PropuestaGuaraniEntity;

@Repository
public interface JpaPropuestaGuaraniRepository extends JpaRepository<PropuestaGuaraniEntity, Integer> {
    List<PropuestaGuaraniEntity> findAllByPropuestaTipo(Integer propuestaTipo);
}

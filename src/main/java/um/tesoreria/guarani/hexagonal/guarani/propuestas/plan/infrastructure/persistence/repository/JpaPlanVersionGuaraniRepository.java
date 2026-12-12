package um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.infrastructure.persistence.entity.PlanVersionGuaraniEntity;

import java.util.Collection;
import java.util.List;

@Repository
public interface JpaPlanVersionGuaraniRepository extends JpaRepository<PlanVersionGuaraniEntity, Integer> {

    @EntityGraph(attributePaths = "planRel")
    List<PlanVersionGuaraniEntity> findAllByPlanVersionIn(Collection<Integer> planVersions);
}

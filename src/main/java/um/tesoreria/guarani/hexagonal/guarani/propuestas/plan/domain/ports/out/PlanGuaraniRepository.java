package um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.domain.ports.out;

import um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.domain.model.PlanGuarani;

import java.util.Collection;
import java.util.List;

public interface PlanGuaraniRepository {
    List<PlanGuarani> findByPlanVersionIn(Collection<Integer> planVersions);
}

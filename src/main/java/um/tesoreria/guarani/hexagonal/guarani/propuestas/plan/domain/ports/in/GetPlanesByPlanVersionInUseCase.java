package um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.domain.model.PlanGuarani;

import java.util.Collection;
import java.util.List;

public interface GetPlanesByPlanVersionInUseCase {
    List<PlanGuarani> getByPlanVersionIn(Collection<Integer> planVersions);
}

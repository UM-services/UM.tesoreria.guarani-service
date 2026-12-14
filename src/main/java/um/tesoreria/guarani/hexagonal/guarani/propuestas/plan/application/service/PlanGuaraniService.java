package um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.domain.model.PlanGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.domain.ports.in.GetPlanesByPlanVersionInUseCase;

import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlanGuaraniService {

    private final GetPlanesByPlanVersionInUseCase getPlanesByPlanVersionInUseCase;

    public List<PlanGuarani> getByPlanVersionIn(Collection<Integer> planVersions) {
        return getPlanesByPlanVersionInUseCase.getByPlanVersionIn(planVersions);
    }
}

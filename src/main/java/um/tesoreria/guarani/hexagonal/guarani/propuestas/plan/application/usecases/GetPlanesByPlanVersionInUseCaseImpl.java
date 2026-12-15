package um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.domain.model.PlanGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.domain.ports.in.GetPlanesByPlanVersionInUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.domain.ports.out.PlanGuaraniRepository;

import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetPlanesByPlanVersionInUseCaseImpl implements GetPlanesByPlanVersionInUseCase {

    private final PlanGuaraniRepository repository;

    @Override
    public List<PlanGuarani> getByPlanVersionIn(Collection<Integer> planVersions) {
        return repository.findByPlanVersionIn(planVersions);
    }
}

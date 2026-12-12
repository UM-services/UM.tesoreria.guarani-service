package um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.domain.model.PlanGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.domain.ports.out.PlanGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.infrastructure.persistence.mapper.PlanGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.infrastructure.persistence.repository.JpaPlanVersionGuaraniRepository;

import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaPlanGuaraniRepositoryAdapter implements PlanGuaraniRepository {

    private final JpaPlanVersionGuaraniRepository jpaPlanVersionGuaraniRepository;
    private final PlanGuaraniMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<PlanGuarani> findByPlanVersionIn(Collection<Integer> planVersions) {
        if (planVersions == null || planVersions.isEmpty()) {
            return List.of();
        }
        return jpaPlanVersionGuaraniRepository.findAllByPlanVersionIn(planVersions).stream()
                .map(mapper::toDomain)
                .toList();
    }
}

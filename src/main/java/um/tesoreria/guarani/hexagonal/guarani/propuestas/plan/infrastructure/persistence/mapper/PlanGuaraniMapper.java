package um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.domain.model.PlanGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.infrastructure.persistence.entity.PlanVersionGuaraniEntity;

@Component
public class PlanGuaraniMapper {

    public PlanGuarani toDomain(PlanVersionGuaraniEntity entity) {
        if (entity == null) {
            return null;
        }
        return PlanGuarani.builder()
                .plan(entity.getPlan())
                .planVersion(entity.getPlanVersion())
                .propuesta(entity.getPlanRel() == null ? null : entity.getPlanRel().getPropuesta())
                .planNombre(entity.getPlanRel() == null ? null : entity.getPlanRel().getNombre())
                .versionNombre(entity.getNombre())
                .estado(entity.getEstado())
                .build();
    }
}

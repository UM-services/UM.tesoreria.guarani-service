package um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.domain.model.RequisitoPresentadoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.infrastructure.persistence.entity.RequisitoPresentadoGuaraniEntity;

@Component
public class RequisitoPresentadoMapper {

    public RequisitoPresentadoGuaraniEntity toEntity(RequisitoPresentadoGuarani domain) {
        if (domain == null) return null;
        return RequisitoPresentadoGuaraniEntity.builder()
                .requisitoPresentado(domain.getRequisitoPresentado())
                .persona(domain.getPersona())
                .requisito(domain.getRequisito())
                .fechaPresentacion(domain.getFechaPresentacion())
                .fechaVencimiento(domain.getFechaVencimiento())
                .fechaAlta(domain.getFechaAlta())
                .requisitoDigital(domain.getRequisitoDigital())
                .observaciones(domain.getObservaciones())
                .build();
    }

    public RequisitoPresentadoGuarani toDomain(RequisitoPresentadoGuaraniEntity entity) {
        if (entity == null) return null;
        return RequisitoPresentadoGuarani.builder()
                .requisitoPresentado(entity.getRequisitoPresentado())
                .persona(entity.getPersona())
                .requisito(entity.getRequisito())
                .fechaPresentacion(entity.getFechaPresentacion())
                .fechaVencimiento(entity.getFechaVencimiento())
                .fechaAlta(entity.getFechaAlta())
                .requisitoDigital(entity.getRequisitoDigital())
                .observaciones(entity.getObservaciones())
                .build();
    }
}

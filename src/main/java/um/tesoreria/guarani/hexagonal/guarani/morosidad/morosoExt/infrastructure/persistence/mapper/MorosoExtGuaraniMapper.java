package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.model.MorosoExtGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.persistence.entity.MorosoExtGuaraniEntity;

@Component
public class MorosoExtGuaraniMapper {

    public MorosoExtGuarani toDomain(MorosoExtGuaraniEntity entity) {
        if (entity == null) {
            return null;
        }
        return MorosoExtGuarani.builder()
                .idMorosoExt(entity.getIdMorosoExt())
                .tipoDeuda(entity.getTipoDeuda())
                .deuda(entity.getDeuda())
                .build();
    }

    public MorosoExtGuaraniEntity toEntity(MorosoExtGuarani domain) {
        if (domain == null) {
            return null;
        }
        return MorosoExtGuaraniEntity.builder()
                .idMorosoExt(domain.getIdMorosoExt())
                .tipoDeuda(domain.getTipoDeuda())
                .deuda(domain.getDeuda())
                .build();
    }
}

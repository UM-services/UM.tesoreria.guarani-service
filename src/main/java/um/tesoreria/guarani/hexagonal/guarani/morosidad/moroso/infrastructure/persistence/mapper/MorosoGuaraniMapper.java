package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.model.MorosoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.persistence.entity.MorosoGuaraniEntity;

@Component
public class MorosoGuaraniMapper {

    public MorosoGuarani toDomain(MorosoGuaraniEntity entity) {
        if (entity == null) {
            return null;
        }
        return MorosoGuarani.builder()
                .idMoroso(entity.getIdMoroso())
                .alumno(entity.getAlumno())
                .nroTransaccion(entity.getNroTransaccion())
                .fecha(entity.getFecha())
                .build();
    }

    public MorosoGuaraniEntity toEntity(MorosoGuarani domain) {
        if (domain == null) {
            return null;
        }
        return MorosoGuaraniEntity.builder()
                .idMoroso(domain.getIdMoroso())
                .alumno(domain.getAlumno())
                .nroTransaccion(domain.getNroTransaccion())
                .fecha(domain.getFecha())
                .build();
    }
}

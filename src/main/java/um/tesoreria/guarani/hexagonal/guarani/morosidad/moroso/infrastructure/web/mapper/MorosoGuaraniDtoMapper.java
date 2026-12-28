package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.model.MorosoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.web.dto.MorosoGuaraniRequest;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.web.dto.MorosoGuaraniResponse;

@Component
public class MorosoGuaraniDtoMapper {

    public MorosoGuaraniResponse toResponse(MorosoGuarani domain) {
        if (domain == null) {
            return null;
        }
        return MorosoGuaraniResponse.builder()
                .idMoroso(domain.getIdMoroso())
                .alumno(domain.getAlumno())
                .nroTransaccion(domain.getNroTransaccion())
                .fecha(domain.getFecha())
                .build();
    }

    public MorosoGuarani toDomain(MorosoGuaraniRequest request) {
        if (request == null) {
            return null;
        }
        return MorosoGuarani.builder()
                .alumno(request.getAlumno())
                .nroTransaccion(request.getNroTransaccion())
                .fecha(request.getFecha())
                .build();
    }
}

package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.model.MorosoExtGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.web.dto.MorosoExtGuaraniCreateRequest;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.web.dto.MorosoExtGuaraniResponse;

@Component
public class MorosoExtGuaraniDtoMapper {

    public MorosoExtGuaraniResponse toResponse(MorosoExtGuarani domain) {
        if (domain == null) {
            return null;
        }
        return MorosoExtGuaraniResponse.builder()
                .idMorosoExt(domain.getIdMorosoExt())
                .tipoDeuda(domain.getTipoDeuda())
                .deuda(domain.getDeuda())
                .build();
    }

    public MorosoExtGuarani toDomain(MorosoExtGuaraniCreateRequest request) {
        if (request == null) {
            return null;
        }
        return MorosoExtGuarani.builder()
                .idMorosoExt(request.getIdMorosoExt())
                .tipoDeuda(request.getTipoDeuda())
                .deuda(request.getDeuda())
                .build();
    }
}

package um.tesoreria.guarani.hexagonal.guarani.morosidad.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.model.MorosidadAlumnoEstado;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.model.MorosidadDeuda;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.infrastructure.web.dto.MorosidadAlumnoResponse;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.infrastructure.web.dto.MorosidadDeudaResponse;

@Component
public class MorosidadAlumnoDtoMapper {

    public MorosidadAlumnoResponse toResponse(MorosidadAlumnoEstado domain) {
        if (domain == null) {
            return null;
        }
        return MorosidadAlumnoResponse.builder()
                .alumno(domain.getAlumno())
                .moroso(domain.getMoroso())
                .idMoroso(domain.getIdMoroso())
                .fecha(domain.getFecha())
                .tiposDeuda(domain.getTiposDeuda() == null ? null : domain.getTiposDeuda().stream()
                        .map(this::toResponse)
                        .toList())
                .build();
    }

    public MorosidadDeudaResponse toResponse(MorosidadDeuda domain) {
        if (domain == null) {
            return null;
        }
        return MorosidadDeudaResponse.builder()
                .tipoDeuda(domain.getTipoDeuda())
                .deuda(domain.getDeuda())
                .build();
    }
}

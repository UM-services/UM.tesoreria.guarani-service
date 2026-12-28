package um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelInputConsulta;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelInputResultado;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelMateriaResultado;
import um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.web.dto.ArancelInputRequest;
import um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.web.dto.ArancelInputResponse;
import um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.web.dto.ArancelMateriaResponse;

@Component
public class ArancelInputDtoMapper {

    public ArancelInputConsulta toDomain(ArancelInputRequest request) {
        if (request == null) return null;
        return ArancelInputConsulta.builder()
                .documento(request.getDocumento())
                .anioAcademico(request.getAnioAcademico())
                .responsableAcademicaId(request.getResponsableAcademicaId())
                .ubicacionId(request.getUbicacionId())
                .planVersion(request.getPlanVersion())
                .build();
    }

    public ArancelInputResponse toResponse(ArancelInputResultado resultado) {
        if (resultado == null) return null;
        return ArancelInputResponse.builder()
                .alumno(resultado.getAlumno())
                .persona(resultado.getPersona())
                .documento(resultado.getDocumento())
                .planVersion(resultado.getPlanVersion())
                .anioAcademico(resultado.getAnioAcademico())
                .materias(resultado.getMaterias() == null ? null
                        : resultado.getMaterias().stream().map(this::toResponse).toList())
                .planMaterias(resultado.getPlanMaterias() == null ? null
                        : resultado.getPlanMaterias().stream().map(this::toResponse).toList())
                .advertencias(resultado.getAdvertencias())
                .build();
    }

    private ArancelMateriaResponse toResponse(ArancelMateriaResultado resultado) {
        if (resultado == null) return null;
        return ArancelMateriaResponse.builder()
                .materiaId(resultado.getMateriaId())
                .nombre(resultado.getNombre())
                .anioPlan(resultado.getAnioPlan())
                .periodo(resultado.getPeriodo())
                .build();
    }
}

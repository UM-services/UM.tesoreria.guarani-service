package um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.model.PersonaDocumentoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.model.TipoDocumentoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.infrastructure.web.dto.PersonaDocumentoGuaraniResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.infrastructure.web.dto.TipoDocumentoResumenResponse;

@Component
public class PersonaDocumentoGuaraniDtoMapper {

    public PersonaDocumentoGuaraniResponse toResponse(PersonaDocumentoGuarani domain) {
        if (domain == null) return null;
        return PersonaDocumentoGuaraniResponse.builder()
                .documento(domain.getDocumento())
                .persona(domain.getPersona())
                .paisDocumento(domain.getPaisDocumento())
                .tipoDocumento(domain.getTipoDocumento())
                .tipoDocumentoRel(toResponse(domain.getTipoDocumentoRel()))
                .nroDocumento(domain.getNroDocumento())
                .fechaOtorgamiento(domain.getFechaOtorgamiento())
                .fechaVencimiento(domain.getFechaVencimiento())
                .validadoConRenaper(domain.getValidadoConRenaper())
                .build();
    }

    private TipoDocumentoResumenResponse toResponse(TipoDocumentoResumen domain) {
        if (domain == null) return null;
        return TipoDocumentoResumenResponse.builder()
                .tipoDocumento(domain.getTipoDocumento())
                .descripcion(domain.getDescripcion())
                .descAbreviada(domain.getDescAbreviada())
                .ordenPrincipal(domain.getOrdenPrincipal())
                .habilitaInscripcion(domain.getHabilitaInscripcion())
                .tipoDeDato(domain.getTipoDeDato())
                .puedeEliminarse(domain.getPuedeEliminarse())
                .expRegularValidacion(domain.getExpRegularValidacion())
                .expRegularMensaje(domain.getExpRegularMensaje())
                .build();
    }
}

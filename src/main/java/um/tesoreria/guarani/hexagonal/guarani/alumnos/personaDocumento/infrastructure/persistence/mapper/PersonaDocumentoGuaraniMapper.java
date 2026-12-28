package um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.model.PersonaDocumentoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.infrastructure.persistence.entity.PersonaDocumentoGuaraniEntity;

@Component
public class PersonaDocumentoGuaraniMapper {

    public PersonaDocumentoGuaraniEntity toEntity(PersonaDocumentoGuarani domain) {
        if (domain == null) return null;
        return PersonaDocumentoGuaraniEntity.builder()
                .documento(domain.getDocumento())
                .persona(domain.getPersona())
                .paisDocumento(domain.getPaisDocumento())
                .tipoDocumento(domain.getTipoDocumento())
                .nroDocumento(domain.getNroDocumento())
                .fechaOtorgamiento(domain.getFechaOtorgamiento())
                .fechaVencimiento(domain.getFechaVencimiento())
                .validadoConRenaper(domain.getValidadoConRenaper())
                .build();
    }

    public PersonaDocumentoGuarani toDomain(PersonaDocumentoGuaraniEntity entity) {
        if (entity == null) return null;
        return PersonaDocumentoGuarani.builder()
                .documento(entity.getDocumento())
                .persona(entity.getPersona())
                .paisDocumento(entity.getPaisDocumento())
                .tipoDocumento(entity.getTipoDocumento())
                .nroDocumento(entity.getNroDocumento())
                .fechaOtorgamiento(entity.getFechaOtorgamiento())
                .fechaVencimiento(entity.getFechaVencimiento())
                .validadoConRenaper(entity.getValidadoConRenaper())
                .build();
    }
}

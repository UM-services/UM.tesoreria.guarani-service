package um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.model.PersonaDocumentoGuarani;

import java.util.List;

public interface FindPersonaDocumentosByNroDocumentoUseCase {
    List<PersonaDocumentoGuarani> findByNroDocumento(String nroDocumento);
}

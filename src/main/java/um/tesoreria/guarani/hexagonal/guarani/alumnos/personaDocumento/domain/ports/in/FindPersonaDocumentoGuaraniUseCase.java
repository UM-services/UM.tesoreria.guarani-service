package um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.model.PersonaDocumentoGuarani;

import java.util.Optional;

public interface FindPersonaDocumentoGuaraniUseCase {
    Optional<PersonaDocumentoGuarani> findByDocumento(Integer documento);
}

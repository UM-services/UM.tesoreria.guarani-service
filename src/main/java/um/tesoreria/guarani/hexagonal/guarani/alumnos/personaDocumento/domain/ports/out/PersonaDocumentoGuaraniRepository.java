package um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.ports.out;

import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.model.PersonaDocumentoGuarani;

import java.util.List;
import java.util.Optional;

public interface PersonaDocumentoGuaraniRepository {
    Optional<PersonaDocumentoGuarani> findByDocumento(Integer documento);
    List<PersonaDocumentoGuarani> findAllByNroDocumento(String nroDocumento);
    List<PersonaDocumentoGuarani> findAllByDigitosNroDocumento(String digitos);
}

package um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.model.NumeroDocumento;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.model.PersonaDocumentoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.ports.in.FindPersonaDocumentosByNroDocumentoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.ports.out.PersonaDocumentoGuaraniRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class FindPersonaDocumentosByNroDocumentoUseCaseImpl implements FindPersonaDocumentosByNroDocumentoUseCase {

    private final PersonaDocumentoGuaraniRepository repository;

    @Override
    public List<PersonaDocumentoGuarani> findByNroDocumento(String nroDocumento) {
        var documentos = repository.findAllByNroDocumento(nroDocumento);
        if (documentos.isEmpty()) {
            String digitos = NumeroDocumento.soloDigitos(nroDocumento);
            if (!digitos.isEmpty()) {
                log.debug("Sin coincidencia exacta para '{}', se busca por los dígitos '{}'", nroDocumento, digitos);
                documentos = repository.findAllByDigitosNroDocumento(digitos);
            }
        }
        return documentos;
    }
}

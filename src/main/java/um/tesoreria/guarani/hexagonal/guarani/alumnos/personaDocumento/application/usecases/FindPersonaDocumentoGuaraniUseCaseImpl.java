package um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.model.PersonaDocumentoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.ports.in.FindPersonaDocumentoGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.ports.out.PersonaDocumentoGuaraniRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FindPersonaDocumentoGuaraniUseCaseImpl implements FindPersonaDocumentoGuaraniUseCase {

    private final PersonaDocumentoGuaraniRepository repository;

    @Override
    public Optional<PersonaDocumentoGuarani> findByDocumento(Integer documento) {
        return repository.findByDocumento(documento);
    }
}

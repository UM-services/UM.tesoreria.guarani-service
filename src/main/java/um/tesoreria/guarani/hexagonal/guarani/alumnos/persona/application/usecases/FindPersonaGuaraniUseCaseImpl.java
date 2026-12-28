package um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.ports.in.FindPersonaGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.ports.out.PersonaGuaraniRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FindPersonaGuaraniUseCaseImpl implements FindPersonaGuaraniUseCase {

    private final PersonaGuaraniRepository repository;

    @Override
    public Optional<PersonaGuarani> findByPersonaId(Integer personaId) {
        return repository.findByPersonaId(personaId);
    }
}

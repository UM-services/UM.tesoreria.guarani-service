package um.tesoreria.guarani.hexagonal.guarani.alumnos.personaContacto.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaContacto.domain.model.PersonaContactoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaContacto.domain.ports.in.GetPersonaContactosByPersonaUseCase;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaContacto.domain.ports.out.PersonaContactoGuaraniRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetPersonaContactosByPersonaUseCaseImpl implements GetPersonaContactosByPersonaUseCase {

    private final PersonaContactoGuaraniRepository repository;

    @Override
    public List<PersonaContactoGuarani> getByPersona(Integer persona) {
        return repository.findAllByPersona(persona);
    }
}

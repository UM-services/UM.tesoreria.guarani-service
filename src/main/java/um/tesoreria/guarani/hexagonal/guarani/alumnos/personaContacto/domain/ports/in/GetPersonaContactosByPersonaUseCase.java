package um.tesoreria.guarani.hexagonal.guarani.alumnos.personaContacto.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaContacto.domain.model.PersonaContactoGuarani;

import java.util.List;

public interface GetPersonaContactosByPersonaUseCase {
    List<PersonaContactoGuarani> getByPersona(Integer persona);
}

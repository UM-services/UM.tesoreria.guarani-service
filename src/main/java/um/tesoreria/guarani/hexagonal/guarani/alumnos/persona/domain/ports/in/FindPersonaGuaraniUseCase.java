package um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaGuarani;

import java.util.Optional;

public interface FindPersonaGuaraniUseCase {
    Optional<PersonaGuarani> findByPersonaId(Integer personaId);
}

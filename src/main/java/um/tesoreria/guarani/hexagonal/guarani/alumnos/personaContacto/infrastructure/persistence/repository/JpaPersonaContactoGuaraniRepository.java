package um.tesoreria.guarani.hexagonal.guarani.alumnos.personaContacto.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaContacto.infrastructure.persistence.entity.PersonaContactoGuaraniEntity;

@Repository
public interface JpaPersonaContactoGuaraniRepository extends JpaRepository<PersonaContactoGuaraniEntity, Integer> {
    List<PersonaContactoGuaraniEntity> findAllByPersona(Integer persona);
}

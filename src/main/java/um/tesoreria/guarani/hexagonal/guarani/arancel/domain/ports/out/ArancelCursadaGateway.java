package um.tesoreria.guarani.hexagonal.guarani.arancel.domain.ports.out;

import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelCursada;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelPlanMateria;

import java.util.Collection;
import java.util.List;

public interface ArancelCursadaGateway {
    List<ArancelCursada> findByAlumnoInAndAnioAcademico(Collection<Integer> alumnos, Integer anioAcademico);

    List<ArancelPlanMateria> findPlanMaterias(Integer planVersion);
}

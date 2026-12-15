package um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.ports.in;

import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.CursadaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.PlanMateriaGuarani;

import java.util.Collection;
import java.util.List;

public interface GetCursadasByAlumnoInAndAnioAcademicoUseCase {
    List<CursadaGuarani> getByAlumnoInAndAnioAcademico(Collection<Integer> alumnos, Integer anioAcademico);

    List<PlanMateriaGuarani> getPlanMaterias(Integer planVersion);
}

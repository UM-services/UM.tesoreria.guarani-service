package um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.CursadaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.PlanMateriaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.ports.in.GetCursadasByAlumnoInAndAnioAcademicoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.ports.out.CursadaGuaraniRepository;

import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetCursadasByAlumnoInAndAnioAcademicoUseCaseImpl
        implements GetCursadasByAlumnoInAndAnioAcademicoUseCase {

    private final CursadaGuaraniRepository repository;

    @Override
    public List<CursadaGuarani> getByAlumnoInAndAnioAcademico(
            Collection<Integer> alumnos, Integer anioAcademico) {
        if (alumnos == null || alumnos.isEmpty() || anioAcademico == null) {
            return List.of();
        }
        return repository.findAllByAlumnoInAndAnioAcademico(alumnos, anioAcademico);
    }

    @Override
    public List<PlanMateriaGuarani> getPlanMaterias(Integer planVersion) {
        return repository.findPlanMateriasByPlanVersion(planVersion);
    }
}

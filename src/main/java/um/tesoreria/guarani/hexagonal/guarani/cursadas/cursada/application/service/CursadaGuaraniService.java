package um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.CursadaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.PlanMateriaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.ports.in.GetAniosLectivosUseCase;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.ports.in.GetCursadasByAlumnoInAndAnioAcademicoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.ports.in.GetCursadasByNroDocumentoAndAnioAcademicoUseCase;

import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CursadaGuaraniService {

    private final GetCursadasByNroDocumentoAndAnioAcademicoUseCase getCursadasByNroDocumentoAndAnioAcademicoUseCase;
    private final GetCursadasByAlumnoInAndAnioAcademicoUseCase getCursadasByAlumnoInAndAnioAcademicoUseCase;
    private final GetAniosLectivosUseCase getAniosLectivosUseCase;

    public List<CursadaGuarani> getAllByNroDocumentoAndAnioAcademico(String nroDocumento, Integer anioAcademico) {
        return getCursadasByNroDocumentoAndAnioAcademicoUseCase.getByNroDocumentoAndAnioAcademico(nroDocumento, anioAcademico);
    }

    public List<CursadaGuarani> getByAlumnoInAndAnioAcademico(Collection<Integer> alumnos, Integer anioAcademico) {
        return getCursadasByAlumnoInAndAnioAcademicoUseCase.getByAlumnoInAndAnioAcademico(alumnos, anioAcademico);
    }

    public List<Integer> getAniosLectivos() {
        return getAniosLectivosUseCase.getAniosLectivos();
    }

    public List<PlanMateriaGuarani> getPlanMaterias(Integer planVersion) {
        return getCursadasByAlumnoInAndAnioAcademicoUseCase.getPlanMaterias(planVersion);
    }
}

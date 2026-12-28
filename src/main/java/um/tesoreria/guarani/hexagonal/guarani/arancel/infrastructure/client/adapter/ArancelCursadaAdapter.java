package um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.client.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelCursada;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelPlanMateria;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.ports.out.ArancelCursadaGateway;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.ports.in.GetCursadasByAlumnoInAndAnioAcademicoUseCase;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ArancelCursadaAdapter implements ArancelCursadaGateway {

    private final GetCursadasByAlumnoInAndAnioAcademicoUseCase getCursadasByAlumnoInAndAnioAcademicoUseCase;

    @Override
    public List<ArancelCursada> findByAlumnoInAndAnioAcademico(Collection<Integer> alumnos, Integer anioAcademico) {
        List<ArancelCursada> cursadas = new ArrayList<>();
        for (var cursada : getCursadasByAlumnoInAndAnioAcademicoUseCase
                .getByAlumnoInAndAnioAcademico(alumnos, anioAcademico)) {
            cursadas.add(ArancelCursada.builder()
                    .alumno(cursada.getAlumno())
                    .responsableAcademica(cursada.getResponsableAcademica())
                    .planVersion(cursada.getPlanVersion())
                    .actividadCodigo(cursada.getActividadCodigo())
                    .actividadNombre(cursada.getActividadNombre())
                    .anioPlan(cursada.getAnioPlan())
                    .periodo(cursada.getPeriodo() == null ? null : cursada.getPeriodo().name())
                    .build());
        }
        return cursadas;
    }

    @Override
    public List<ArancelPlanMateria> findPlanMaterias(Integer planVersion) {
        List<ArancelPlanMateria> materias = new ArrayList<>();
        for (var materia : getCursadasByAlumnoInAndAnioAcademicoUseCase.getPlanMaterias(planVersion)) {
            materias.add(ArancelPlanMateria.builder()
                    .materiaId(materia.getMateriaId())
                    .anioPlan(materia.getAnioPlan())
                    .periodo(materia.getPeriodo() == null ? null : materia.getPeriodo().name())
                    .build());
        }
        return materias;
    }
}

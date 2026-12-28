package um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.client.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.CursadaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.PeriodoCursada;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.PlanMateriaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.ports.in.GetCursadasByAlumnoInAndAnioAcademicoUseCase;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArancelCursadaAdapterTest {

    @Mock
    private GetCursadasByAlumnoInAndAnioAcademicoUseCase getCursadasUseCase;

    @InjectMocks
    private ArancelCursadaAdapter adapter;

    @Test
    void mapsCursadasAndTranslatesThePeriodName() {
        when(getCursadasUseCase.getByAlumnoInAndAnioAcademico(Set.of(1), 2027)).thenReturn(List.of(
                CursadaGuarani.builder().alumno(1).responsableAcademica(8).planVersion(215)
                        .actividadCodigo("ADM-I").actividadNombre("ADMINISTRACIÓN I").anioPlan(1)
                        .periodo(PeriodoCursada.PRIMER_SEMESTRE).build(),
                CursadaGuarani.builder().alumno(1).responsableAcademica(8).planVersion(215)
                        .actividadCodigo("ECO").actividadNombre("ECONOMÍA").anioPlan(1).periodo(null).build()));

        var resultado = adapter.findByAlumnoInAndAnioAcademico(Set.of(1), 2027);

        assertThat(resultado).hasSize(2);
        assertThat(resultado.get(0).getAlumno()).isEqualTo(1);
        assertThat(resultado.get(0).getResponsableAcademica()).isEqualTo(8);
        assertThat(resultado.get(0).getPlanVersion()).isEqualTo(215);
        assertThat(resultado.get(0).getActividadCodigo()).isEqualTo("ADM-I");
        assertThat(resultado.get(0).getActividadNombre()).isEqualTo("ADMINISTRACIÓN I");
        assertThat(resultado.get(0).getAnioPlan()).isEqualTo(1);
        assertThat(resultado.get(0).getPeriodo()).isEqualTo("PRIMER_SEMESTRE");
        assertThat(resultado.get(1).getPeriodo()).isNull();
    }

    @Test
    void mapsPlanMateriasAndTranslatesThePeriodName() {
        when(getCursadasUseCase.getPlanMaterias(215)).thenReturn(List.of(
                PlanMateriaGuarani.builder().materiaId(101).anioPlan(1).periodo(PeriodoCursada.SEGUNDO_SEMESTRE).build(),
                PlanMateriaGuarani.builder().materiaId(102).anioPlan(2).periodo(null).build()));

        var resultado = adapter.findPlanMaterias(215);

        assertThat(resultado).hasSize(2);
        assertThat(resultado.get(0).getMateriaId()).isEqualTo(101);
        assertThat(resultado.get(0).getAnioPlan()).isEqualTo(1);
        assertThat(resultado.get(0).getPeriodo()).isEqualTo("SEGUNDO_SEMESTRE");
        assertThat(resultado.get(1).getPeriodo()).isNull();
    }
}

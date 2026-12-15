package um.tesoreria.guarani.hexagonal.guarani.arancel.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.application.service.AlumnoGuaraniService;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.web.dto.ArancelInputRequest;
import um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.web.dto.ArancelInputResponse;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.application.service.CursadaGuaraniService;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.CursadaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.PeriodoCursada;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.PlanMateriaGuarani;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArancelInputServiceTest {

    @Mock
    private AlumnoGuaraniService alumnoService;

    @Mock
    private CursadaGuaraniService cursadaService;

    @InjectMocks
    private ArancelInputService service;

    @Test
    void devuelveMateriasYPlanSinEscribirNada() {
        var alumno = AlumnoGuarani.builder()
                .alumno(1).persona(205530).ubicacion(1).planVersion(215).calidad("A").build();
        when(alumnoService.getAllByNroDocumento("48396723")).thenReturn(List.of(alumno));

        var cursadas = List.of(
                cursada("ADM-I", 1, PeriodoCursada.PRIMER_SEMESTRE),
                cursada("ECO", 1, PeriodoCursada.SEGUNDO_SEMESTRE));
        when(cursadaService.getByAlumnoInAndAnioAcademico(Set.of(1), 2027)).thenReturn(cursadas);

        var plan = List.of(
                plan(101, 1, PeriodoCursada.PRIMER_SEMESTRE),
                plan(102, 1, PeriodoCursada.SEGUNDO_SEMESTRE));
        when(cursadaService.getPlanMaterias(215)).thenReturn(plan);

        ArancelInputResponse response = service.getInput(request());

        assertThat(response.getAlumno()).isEqualTo(1);
        assertThat(response.getPersona()).isEqualTo(205530);
        assertThat(response.getPlanVersion()).isEqualTo(215);
        assertThat(response.getMaterias()).hasSize(2);
        assertThat(response.getMaterias().get(0).getPeriodo()).isEqualTo("PRIMER_SEMESTRE");
        assertThat(response.getPlanMaterias()).hasSize(2);
        assertThat(response.getAdvertencias()).isEmpty();
    }

    @Test
    void sinAlumnoDevuelveListasVaciasYAdvertencia() {
        when(alumnoService.getAllByNroDocumento("999")).thenReturn(List.of());

        var request = request();
        request.setDocumento("999");
        ArancelInputResponse response = service.getInput(request);

        assertThat(response.getAlumno()).isNull();
        assertThat(response.getMaterias()).isEmpty();
        assertThat(response.getPlanMaterias()).isEmpty();
        assertThat(response.getAdvertencias()).anyMatch(a -> a.contains("No se encontró alumno"));
    }

    private ArancelInputRequest request() {
        return ArancelInputRequest.builder()
                .documento("48396723").anioAcademico(2027)
                .responsableAcademicaId(8).ubicacionId(1).planVersion(215)
                .build();
    }

    private CursadaGuarani cursada(String codigo, Integer anioPlan, PeriodoCursada periodo) {
        return CursadaGuarani.builder()
                .alumno(1).responsableAcademica(8).planVersion(215)
                .actividadCodigo(codigo).actividadNombre("Materia " + codigo)
                .anioPlan(anioPlan).periodo(periodo)
                .build();
    }

    private PlanMateriaGuarani plan(Integer id, Integer anioPlan, PeriodoCursada periodo) {
        return PlanMateriaGuarani.builder().materiaId(id).anioPlan(anioPlan).periodo(periodo).build();
    }
}

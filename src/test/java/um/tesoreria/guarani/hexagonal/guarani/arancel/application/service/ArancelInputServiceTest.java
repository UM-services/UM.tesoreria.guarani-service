package um.tesoreria.guarani.hexagonal.guarani.arancel.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelAlumno;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelCursada;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelInputConsulta;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelInputResultado;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelPlanMateria;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.ports.out.ArancelAlumnoGateway;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.ports.out.ArancelCursadaGateway;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArancelInputServiceTest {

    @Mock
    private ArancelAlumnoGateway alumnoGateway;

    @Mock
    private ArancelCursadaGateway cursadaGateway;

    @InjectMocks
    private ArancelInputService service;

    @Test
    void devuelveMateriasYPlanSinEscribirNada() {
        var alumno = ArancelAlumno.builder()
                .alumno(1).persona(205530).ubicacion(1).planVersion(215).build();
        when(alumnoGateway.findByDocumento("48396723")).thenReturn(List.of(alumno));

        var cursadas = List.of(
                cursada("ADM-I", 1, "PRIMER_SEMESTRE"),
                cursada("ECO", 1, "SEGUNDO_SEMESTRE"));
        when(cursadaGateway.findByAlumnoInAndAnioAcademico(Set.of(1), 2027)).thenReturn(cursadas);

        var plan = List.of(
                plan(101, 1, "PRIMER_SEMESTRE"),
                plan(102, 1, "SEGUNDO_SEMESTRE"));
        when(cursadaGateway.findPlanMaterias(215)).thenReturn(plan);

        ArancelInputResultado response = service.getInput(request());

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
        when(alumnoGateway.findByDocumento("999")).thenReturn(List.of());

        var request = request();
        request.setDocumento("999");
        ArancelInputResultado response = service.getInput(request);

        assertThat(response.getAlumno()).isNull();
        assertThat(response.getMaterias()).isEmpty();
        assertThat(response.getPlanMaterias()).isEmpty();
        assertThat(response.getAdvertencias()).anyMatch(a -> a.contains("No se encontró alumno"));
    }

    private ArancelInputConsulta request() {
        return ArancelInputConsulta.builder()
                .documento("48396723").anioAcademico(2027)
                .responsableAcademicaId(8).ubicacionId(1).planVersion(215)
                .build();
    }

    private ArancelCursada cursada(String codigo, Integer anioPlan, String periodo) {
        return ArancelCursada.builder()
                .alumno(1).responsableAcademica(8).planVersion(215)
                .actividadCodigo(codigo).actividadNombre("Materia " + codigo)
                .anioPlan(anioPlan).periodo(periodo)
                .build();
    }

    private ArancelPlanMateria plan(Integer id, Integer anioPlan, String periodo) {
        return ArancelPlanMateria.builder().materiaId(id).anioPlan(anioPlan).periodo(periodo).build();
    }
}

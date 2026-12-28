package um.tesoreria.guarani.hexagonal.guarani.matriculados.infrastructure.client.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.academicas.responsableAcademica.domain.model.ResponsableAcademicaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.academicas.responsableAcademica.domain.ports.in.GetAllResponsablesAcademicasUseCase;
import um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacion.domain.model.UbicacionGuarani;
import um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacion.domain.ports.in.GetAllUbicacionesUseCase;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPersona;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPersonaDocumento;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPersonaTipoDocumento;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.in.GetAlumnosByPropuestaInAndUbicacionUseCase;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.CursadaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.PeriodoCursada;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.ports.in.GetAniosLectivosUseCase;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.ports.in.GetCursadasByAlumnoInAndAnioAcademicoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.PeriodoMateria;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.domain.model.PlanGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.domain.ports.in.GetPlanesByPlanVersionInUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.PropuestaResponsableAcademicaResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model.ResponsableAcademicaResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.PropuestaAspiraGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.ports.in.GetPropuestaAspirasByAnioAcademicoAndPropuestaInUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model.PropuestaResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model.PropuestaResponsableAcademicaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model.PropuestaTipoResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.ports.in.GetPropuestasResponsableAcademicaByResponsableAcademicaUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaTipo.domain.model.PropuestaTipoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaTipo.domain.ports.in.GetAllPropuestaTiposUseCase;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GuaraniMatriculadosAdapterTest {

    @Mock
    private GetPropuestasResponsableAcademicaByResponsableAcademicaUseCase propuestaResponsableAcademicaUseCase;
    @Mock
    private GetPropuestaAspirasByAnioAcademicoAndPropuestaInUseCase propuestaAspiraUseCase;
    @Mock
    private GetAlumnosByPropuestaInAndUbicacionUseCase alumnosUseCase;
    @Mock
    private GetCursadasByAlumnoInAndAnioAcademicoUseCase cursadaUseCase;
    @Mock
    private GetAniosLectivosUseCase aniosLectivosUseCase;
    @Mock
    private GetPlanesByPlanVersionInUseCase planesUseCase;
    @Mock
    private GetAllPropuestaTiposUseCase propuestaTipoUseCase;
    @Mock
    private GetAllResponsablesAcademicasUseCase responsablesAcademicasUseCase;
    @Mock
    private GetAllUbicacionesUseCase ubicacionesUseCase;

    @InjectMocks
    private GuaraniMatriculadosAdapter adapter;

    @Test
    void mapsCarrerasFromThePublicProposalPorts() {
        when(propuestaTipoUseCase.getAll()).thenReturn(List.of(
                PropuestaTipoGuarani.builder().propuestaTipo(200).descripcion("Grado").build()));
        when(propuestaResponsableAcademicaUseCase.getByResponsableAcademica(8)).thenReturn(List.of(
                PropuestaResponsableAcademicaGuarani.builder()
                        .propuesta(28).responsableAcademica(8)
                        .responsableAcademicaRel(ResponsableAcademicaResumen.builder().responsableAcademica(8).build())
                        .propuestaRel(PropuestaResumen.builder().propuesta(28).nombre("Licenciatura")
                                .propuestaTipo(200).build())
                        .build()));

        var resultado = adapter.findCarreras(8, 200, null);

        assertThat(resultado).singleElement().satisfies(c -> {
            assertThat(c.getPropuesta()).isEqualTo(28);
            assertThat(c.getNombre()).isEqualTo("Licenciatura");
            assertThat(c.getPropuestaTipo()).isEqualTo(200);
            assertThat(c.getPropuestaTipoNombre()).isEqualTo("Grado");
        });
    }

    @Test
    void mapsAspirantesAlumnosMateriasYPlanes() {
        when(propuestaAspiraUseCase.getByAnioAcademicoAndPropuestaIn(2027, Set.of(28))).thenReturn(List.of(
                PropuestaAspiraGuarani.builder().persona(205530).propuesta(28).situacionAsp(2)
                        .fechaInscripcion(LocalDate.of(2026, 12, 11)).build()));
        assertThat(adapter.findAspirantes(2027, Set.of(28))).singleElement().satisfies(a -> {
            assertThat(a.getPersona()).isEqualTo(205530);
            assertThat(a.getSituacionAsp()).isEqualTo(2);
            assertThat(a.getFechaInscripcion()).isEqualTo(LocalDate.of(2026, 12, 11));
        });

        when(alumnosUseCase.getByPropuestaInAndUbicacion(Set.of(28), 1)).thenReturn(List.of(
                AlumnoGuarani.builder().alumno(49945).persona(205530).propuesta(28).planVersion(215)
                        .ubicacion(1).calidad("A")
                        .personaRel(AlumnoPersona.builder().persona(205530).apellido("HORMILLA").nombres("Armando")
                                .documentoPrincipalRel(AlumnoPersonaDocumento.builder().nroDocumento("48396723")
                                        .tipoDocumentoRel(AlumnoPersonaTipoDocumento.builder().descripcion("DNI").build())
                                        .build())
                                .build())
                        .build()));
        var alumnos = adapter.findAlumnos(Set.of(28), 1, false);
        assertThat(alumnos).singleElement().satisfies(a -> {
            assertThat(a.getAlumno()).isEqualTo(49945);
            assertThat(a.getDocumento()).isEqualTo("48396723");
            assertThat(a.getTipoDocumento()).isEqualTo("DNI");
            assertThat(a.getApellido()).isEqualTo("HORMILLA");
        });

        when(cursadaUseCase.getByAlumnoInAndAnioAcademico(Set.of(49945), 2027)).thenReturn(List.of(
                CursadaGuarani.builder().alumno(49945).actividadCodigo("06022019-101").actividadNombre("ADMINISTRACIÓN I")
                        .comisionNombre("MZ-A").anioPlan(1).periodo(PeriodoCursada.PRIMER_SEMESTRE)
                        .periodoLectivo(65).periodoLectivoNombre("Lectivo 2027- FCE").periodoNombre("Semestre 1")
                        .anioCursada((short) 1).fechaInscripcion(LocalDate.of(2026, 2, 10)).build()));
        assertThat(adapter.findMaterias(Set.of(49945), 2027)).singleElement().satisfies(m -> {
            assertThat(m.getMateria()).isEqualTo("ADMINISTRACIÓN I");
            assertThat(m.getPeriodo()).isEqualTo(PeriodoMateria.PRIMER_SEMESTRE);
            assertThat(m.getEstado()).isEqualTo("A");
            assertThat(m.getAnioPlan()).isEqualTo(1);
        });

        when(planesUseCase.getByPlanVersionIn(Set.of(215))).thenReturn(List.of(
                PlanGuarani.builder().plan(16).planVersion(215).propuesta(28).planNombre("2019").versionNombre("V1.2").build()));
        assertThat(adapter.findPlanes(Set.of(215))).containsKey(215);
        assertThat(adapter.findPlanes(Set.of(215)).get(215).getPlanNombre()).isEqualTo("2019");

        when(aniosLectivosUseCase.getAniosLectivos()).thenReturn(List.of(2027, 2026));
        assertThat(adapter.findAniosLectivos()).containsExactly(2027, 2026);

        when(responsablesAcademicasUseCase.getAll()).thenReturn(List.of(
                ResponsableAcademicaGuarani.builder().responsableAcademica(8).nombre("Facultad de Ciencias Económicas").build()));
        assertThat(adapter.findResponsableAcademicaNombre(8)).isEqualTo("Facultad de Ciencias Económicas");
        assertThat(adapter.findResponsableAcademicaNombre(99)).isNull();

        when(ubicacionesUseCase.getAll()).thenReturn(List.of(
                UbicacionGuarani.builder().ubicacion(1).nombre("Mendoza").build()));
        assertThat(adapter.findUbicacionNombre(1)).isEqualTo("Mendoza");
        assertThat(adapter.findUbicacionNombre(99)).isNull();
    }
}

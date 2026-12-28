package um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.in.FindAlumnoGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model.PeriodoCursada;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.entity.PeriodoGenericoGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.mapper.CursadaGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.repository.JpaElementoPlanGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.repository.JpaInscripcionCursadaGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.repository.JpaPeriodoGenericoGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.repository.JpaPeriodoGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.PropuestaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.PropuestaResponsableAcademicaResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.ports.in.FindPropuestaGuaraniUseCase;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.CursadaEntityFixtures.elementoPlan;
import static um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.persistence.CursadaEntityFixtures.inscripcion;

@ExtendWith(MockitoExtension.class)
class JpaCursadaGuaraniRepositoryAdapterTest {

    @Mock
    private JpaInscripcionCursadaGuaraniRepository jpaInscripcionRepository;

    @Mock
    private JpaElementoPlanGuaraniRepository jpaElementoPlanRepository;

    @Mock
    private JpaPeriodoGenericoGuaraniRepository jpaPeriodoGenericoRepository;

    @Mock
    private JpaPeriodoGuaraniRepository jpaPeriodoGuaraniRepository;

    @Mock
    private FindAlumnoGuaraniUseCase findAlumnoGuaraniUseCase;

    @Mock
    private FindPropuestaGuaraniUseCase findPropuestaGuaraniUseCase;

    @Spy
    private CursadaGuaraniMapper mapper = new CursadaGuaraniMapper();

    @InjectMocks
    private JpaCursadaGuaraniRepositoryAdapter adapter;

    private void stubAlumno(Integer alumnoId, Integer propuesta, Short anioCursada) {
        when(findAlumnoGuaraniUseCase.findByAlumnoId(alumnoId))
                .thenReturn(Optional.of(AlumnoGuarani.builder().alumno(alumnoId).propuesta(propuesta)
                        .anioCursada(anioCursada).build()));
    }

    private void stubPropuesta(int propuesta, String nombre, Integer... responsables) {
        var ras = new ArrayList<PropuestaResponsableAcademicaResumen>();
        for (Integer responsable : responsables) {
            ras.add(PropuestaResponsableAcademicaResumen.builder()
                    .propuesta(propuesta).responsableAcademica(responsable).build());
        }
        when(findPropuestaGuaraniUseCase.findByPropuestaId(propuesta))
                .thenReturn(Optional.of(PropuestaGuarani.builder()
                        .propuesta(propuesta).nombre(nombre).responsablesAcademicas(ras).build()));
    }

    @Test
    void queriesAcceptedInscripcionesWithABigDecimalYear() {
        when(jpaInscripcionRepository.findAllByAlumnoInAndEstadoAndComisionRel_PeriodoLectivoRel_PeriodoRel_AnioAcademico(
                any(), any(), any())).thenReturn(List.of());

        adapter.findAllByAlumnoInAndAnioAcademico(Set.of(1, 2), 2026);

        verify(jpaInscripcionRepository)
                .findAllByAlumnoInAndEstadoAndComisionRel_PeriodoLectivoRel_PeriodoRel_AnioAcademico(
                        Set.of(1, 2), "A", BigDecimal.valueOf(2026));
    }

    @Test
    void doesNotQueryPlansWhenThereAreNoInscripciones() {
        when(jpaInscripcionRepository.findAllByAlumnoInAndEstadoAndComisionRel_PeriodoLectivoRel_PeriodoRel_AnioAcademico(
                any(), any(), any())).thenReturn(List.of());

        assertThat(adapter.findAllByAlumnoInAndAnioAcademico(Set.of(1), 2026)).isEmpty();

        verifyNoInteractions(jpaElementoPlanRepository, jpaPeriodoGenericoRepository,
                findAlumnoGuaraniUseCase, findPropuestaGuaraniUseCase);
    }

    @Test
    void groupsPlansByTheExactPlanVersionAndElementPair() {
        var insc = inscripcion(11, 7, 40, "ACT-1", 4321, 1, "Anual", 345, (short) 1);
        when(jpaInscripcionRepository.findAllByAlumnoInAndEstadoAndComisionRel_PeriodoLectivoRel_PeriodoRel_AnioAcademico(
                any(), any(), any())).thenReturn(List.of(insc));
        when(jpaElementoPlanRepository.findAllByPlanVersionInAndElementoRevisionRel_ElementoIn(anyCollection(), anyCollection()))
                .thenReturn(List.of(
                        elementoPlan(1, 7, 40, (short) 2),
                        elementoPlan(2, 8, 40, (short) 4),
                        elementoPlan(3, 7, 41, (short) 5)));
        stubAlumno(111, 345, (short) 1);
        stubPropuesta(345, "Propuesta A");

        var resultado = adapter.findAllByAlumnoInAndAnioAcademico(Set.of(111), 2026);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getAnioPlan()).isEqualTo(2);
        verify(jpaElementoPlanRepository).findAllByPlanVersionInAndElementoRevisionRel_ElementoIn(Set.of(7), Set.of(40));
    }

    @Test
    void keepsTheCursadaWithANullAnioPlanWhenThePairHasNoPlan() {
        var insc = inscripcion(11, 7, 40, "ACT-1", 4321, 1, "Anual", 345, (short) 1);
        when(jpaInscripcionRepository.findAllByAlumnoInAndEstadoAndComisionRel_PeriodoLectivoRel_PeriodoRel_AnioAcademico(
                any(), any(), any())).thenReturn(List.of(insc));
        when(jpaElementoPlanRepository.findAllByPlanVersionInAndElementoRevisionRel_ElementoIn(anyCollection(), anyCollection()))
                .thenReturn(List.of(elementoPlan(2, 8, 40, (short) 4)));
        stubAlumno(111, 345, (short) 1);
        stubPropuesta(345, "Propuesta A");

        var resultado = adapter.findAllByAlumnoInAndAnioAcademico(Set.of(111), 2026);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getAnioPlan()).isNull();
    }

    @Test
    void picksTheLowestResponsableOrNull() {
        var conVarias = inscripcion(11, 7, 40, "ACT-1", 4321, 1, "Anual", 345, (short) 1);
        var sinResponsables = inscripcion(12, 7, 41, "ACT-2", 4321, 1, "Anual", 346, (short) 1);
        when(jpaInscripcionRepository.findAllByAlumnoInAndEstadoAndComisionRel_PeriodoLectivoRel_PeriodoRel_AnioAcademico(
                any(), any(), any())).thenReturn(List.of(conVarias, sinResponsables));
        when(jpaElementoPlanRepository.findAllByPlanVersionInAndElementoRevisionRel_ElementoIn(anyCollection(), anyCollection()))
                .thenReturn(List.of());
        stubAlumno(111, 345, (short) 1);
        stubAlumno(112, 346, (short) 1);
        stubPropuesta(345, "Propuesta A", 30, 12, 20);
        stubPropuesta(346, "Propuesta B");

        var resultado = adapter.findAllByAlumnoInAndAnioAcademico(Set.of(111, 112), 2026);

        assertThat(resultado).hasSize(2);
        assertThat(resultado.get(0).getResponsableAcademica()).isEqualTo(12);
        assertThat(resultado.get(0).getPropuestaNombre()).isEqualTo("Propuesta A");
        assertThat(resultado.get(1).getResponsableAcademica()).isNull();
    }

    @Test
    void takesThePeriodoFromThePlanOfTheExactPair() {
        var insc = inscripcion(11, 219, 40, "04012005-202", 856, 1, "Anual", 5, null);
        when(jpaInscripcionRepository.findAllByAlumnoInAndEstadoAndComisionRel_PeriodoLectivoRel_PeriodoRel_AnioAcademico(
                any(), any(), any())).thenReturn(List.of(insc));
        when(jpaElementoPlanRepository.findAllByPlanVersionInAndElementoRevisionRel_ElementoIn(anyCollection(), anyCollection()))
                .thenReturn(List.of(
                        elementoPlan(1, 219, 40, (short) 2, 5),
                        elementoPlan(2, 8, 40, (short) 2, 4),
                        elementoPlan(3, 219, 41, (short) 3, 4)));
        stubAlumno(111, 5, null);
        stubPropuesta(5, "Propuesta X");
        when(jpaPeriodoGenericoRepository.findAllById(any())).thenReturn(List.of(
                PeriodoGenericoGuaraniEntity.builder().periodoGenerico(4).nombre("Semestre 1").build(),
                PeriodoGenericoGuaraniEntity.builder().periodoGenerico(5).nombre("Semestre 2").build()));

        var resultado = adapter.findAllByAlumnoInAndAnioAcademico(Set.of(43590), 2026);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getPeriodo()).isEqualTo(PeriodoCursada.SEGUNDO_SEMESTRE);
        assertThat(resultado.get(0).getPeriodoNombre()).isEqualTo("Semestre 2");
        verify(jpaPeriodoGenericoRepository).findAllById(eq(Set.of(4, 5)));
    }
}

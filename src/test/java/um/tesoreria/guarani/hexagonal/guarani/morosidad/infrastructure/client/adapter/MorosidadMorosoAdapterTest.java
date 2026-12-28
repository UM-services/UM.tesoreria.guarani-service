package um.tesoreria.guarani.hexagonal.guarani.morosidad.infrastructure.client.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.application.exception.MorosidadConflictoException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.model.MorosoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.in.CreateMorosoGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.in.DeleteMorosoGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.ports.in.GetMorososGuaraniByAlumnoUseCase;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MorosidadMorosoAdapterTest {

    @Mock
    private GetMorososGuaraniByAlumnoUseCase getMorososByAlumnoUseCase;

    @Mock
    private CreateMorosoGuaraniUseCase createMorosoUseCase;

    @Mock
    private DeleteMorosoGuaraniUseCase deleteMorosoUseCase;

    @InjectMocks
    private MorosidadMorosoAdapter adapter;

    @Test
    void mapsTheCabecerasOfAnAlumno() {
        when(getMorososByAlumnoUseCase.getByAlumno(4353)).thenReturn(List.of(
                MorosoGuarani.builder().idMoroso(56112).alumno(4353).nroTransaccion(70001)
                        .fecha(LocalDate.of(2026, 12, 17)).build()));

        var resultado = adapter.findByAlumno(4353);

        assertThat(resultado).singleElement().satisfies(m -> {
            assertThat(m.getIdMoroso()).isEqualTo(56112);
            assertThat(m.getAlumno()).isEqualTo(4353);
            assertThat(m.getNroTransaccion()).isEqualTo(70001);
            assertThat(m.getFecha()).isEqualTo(LocalDate.of(2026, 12, 17));
        });
    }

    @Test
    void createsTheCabeceraWithScalarValues() {
        var fecha = LocalDate.of(2026, 12, 24);
        when(createMorosoUseCase.create(4353, 70001, fecha))
                .thenReturn(MorosoGuarani.builder().idMoroso(56160).alumno(4353).nroTransaccion(70001).fecha(fecha).build());

        var resultado = adapter.create(4353, 70001, fecha);

        assertThat(resultado.getIdMoroso()).isEqualTo(56160);
        assertThat(resultado.getFecha()).isEqualTo(fecha);
        verify(createMorosoUseCase).create(4353, 70001, fecha);
    }

    @Test
    void translatesADuplicateErrorIntoAConflict() {
        var fecha = LocalDate.of(2026, 12, 24);
        when(createMorosoUseCase.create(4353, 70001, fecha))
                .thenThrow(new IllegalStateException("Ya existe un moroso con nroTransaccion: 70001"));

        assertThatThrownBy(() -> adapter.create(4353, 70001, fecha))
                .isInstanceOf(MorosidadConflictoException.class)
                .hasMessageContaining("Ya existe");
    }

    @Test
    void propagatesDataIntegrityViolations() {
        var fecha = LocalDate.of(2026, 12, 24);
        when(createMorosoUseCase.create(4353, 70001, fecha))
                .thenThrow(new DataIntegrityViolationException("constraint"));

        assertThatThrownBy(() -> adapter.create(4353, 70001, fecha))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void deletesByScalarId() {
        adapter.delete(56112);

        verify(deleteMorosoUseCase).delete(56112);
    }
}

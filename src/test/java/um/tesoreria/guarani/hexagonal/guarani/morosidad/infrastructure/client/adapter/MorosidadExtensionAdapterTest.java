package um.tesoreria.guarani.hexagonal.guarani.morosidad.infrastructure.client.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.application.exception.MorosidadConflictoException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.model.MorosoExtGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.in.CreateMorosoExtGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.in.DeleteMorosoExtGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.in.GetMorososExtGuaraniByIdMorosoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.ports.in.UpdateMorosoExtGuaraniUseCase;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MorosidadExtensionAdapterTest {

    @Mock
    private GetMorososExtGuaraniByIdMorosoUseCase getExtensionsUseCase;

    @Mock
    private CreateMorosoExtGuaraniUseCase createExtensionUseCase;

    @Mock
    private UpdateMorosoExtGuaraniUseCase updateExtensionUseCase;

    @Mock
    private DeleteMorosoExtGuaraniUseCase deleteExtensionUseCase;

    @InjectMocks
    private MorosidadExtensionAdapter adapter;

    @Test
    void mapsTheExtensionsOfACabecera() {
        when(getExtensionsUseCase.getByIdMoroso(56112)).thenReturn(List.of(
                MorosoExtGuarani.builder().idMorosoExt(56112).tipoDeuda((short) 1).deuda(new BigDecimal("150.25")).build()));

        var resultado = adapter.findByIdMoroso(56112);

        assertThat(resultado).singleElement().satisfies(e -> {
            assertThat(e.getTipoDeuda()).isEqualTo((short) 1);
            assertThat(e.getDeuda()).isEqualByComparingTo("150.25");
        });
    }

    @Test
    void createsUpdatesAndDeletesWithScalarValues() {
        adapter.create(56112, (short) 1, new BigDecimal("150.25"));
        adapter.update(56112, (short) 1, new BigDecimal("99.90"));
        adapter.delete(56112, (short) 1);

        verify(createExtensionUseCase).create(56112, (short) 1, new BigDecimal("150.25"));
        verify(updateExtensionUseCase).update(56112, (short) 1, new BigDecimal("99.90"));
        verify(deleteExtensionUseCase).delete(56112, (short) 1);
    }

    @Test
    void translatesADuplicateErrorIntoAConflict() {
        when(createExtensionUseCase.create(56112, (short) 1, BigDecimal.ONE))
                .thenThrow(new IllegalStateException("duplicado"));

        assertThatThrownBy(() -> adapter.create(56112, (short) 1, BigDecimal.ONE))
                .isInstanceOf(MorosidadConflictoException.class)
                .hasMessage("duplicado");
    }

    @Test
    void propagatesDataIntegrityViolations() {
        when(createExtensionUseCase.create(56112, (short) 1, BigDecimal.ONE))
                .thenThrow(new DataIntegrityViolationException("constraint"));

        assertThatThrownBy(() -> adapter.create(56112, (short) 1, BigDecimal.ONE))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}

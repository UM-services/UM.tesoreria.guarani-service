package um.tesoreria.guarani.hexagonal.guarani.morosidad.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.application.exception.MorosidadAlumnoException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.model.MorosidadAlumnoEstado;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.model.MorosidadExtension;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.model.MorosidadMoroso;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.ports.out.MorosidadAlumnoGateway;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.ports.out.MorosidadExtensionGateway;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.ports.out.MorosidadMorosoGateway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplyMorosidadAlumnoUseCaseImplTest {

    private static final Integer ALUMNO = 4353;
    private static final Integer ID_MOROSO = 56112;
    private static final LocalDate FECHA = LocalDate.of(2026, 12, 17);

    @Mock
    private MorosidadMorosoGateway morosoGateway;

    @Mock
    private MorosidadExtensionGateway extensionGateway;

    @Mock
    private MorosidadAlumnoGateway alumnoGateway;

    private ApplyMorosidadAlumnoUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new ApplyMorosidadAlumnoUseCaseImpl(morosoGateway, extensionGateway, alumnoGateway);
        lenient().when(alumnoGateway.existsAlumno(ALUMNO)).thenReturn(true);
    }

    @Test
    void altaSinCabeceraCreaMorosoConFechaActualYExtTipo1() {
        MorosidadMoroso nueva = MorosidadMoroso.builder()
                .idMoroso(56160).alumno(ALUMNO).nroTransaccion(70001).fecha(LocalDate.now()).build();
        MorosidadExtension ext1 = ext((short) 1, "150.25");
        when(morosoGateway.findByAlumno(ALUMNO)).thenReturn(List.of());
        when(morosoGateway.create(eq(ALUMNO), eq(70001), any(LocalDate.class))).thenReturn(nueva);
        when(extensionGateway.findByIdMoroso(56160)).thenReturn(List.of(), List.of(ext1));

        MorosidadAlumnoEstado estado = useCase.apply(ALUMNO, true, 70001, new BigDecimal("150.25"));

        verify(morosoGateway).create(eq(ALUMNO), eq(70001), any(LocalDate.class));
        verify(extensionGateway).create(56160, (short) 1, new BigDecimal("150.25"));

        assertThat(estado.getMoroso()).isTrue();
        assertThat(estado.getIdMoroso()).isEqualTo(56160);
        assertThat(estado.getTiposDeuda()).hasSize(1);
        assertThat(estado.getTiposDeuda().getFirst().getTipoDeuda()).isEqualTo((short) 1);
    }

    @Test
    void altaConTipo1ExistenteActualizaDeudaSinDuplicarYConservaFecha() {
        MorosidadMoroso cabecera = cabecera();
        MorosidadExtension extVieja = ext((short) 1, "10.00");
        MorosidadExtension extNueva = ext((short) 1, "99.90");
        when(morosoGateway.findByAlumno(ALUMNO)).thenReturn(List.of(cabecera));
        when(extensionGateway.findByIdMoroso(ID_MOROSO)).thenReturn(List.of(extVieja), List.of(extNueva));

        MorosidadAlumnoEstado estado = useCase.apply(ALUMNO, true, 70001, new BigDecimal("99.90"));

        verify(morosoGateway, never()).create(any(), any(), any());
        verify(extensionGateway, never()).create(any(), any(), any());
        verify(extensionGateway).update(ID_MOROSO, (short) 1, new BigDecimal("99.90"));
        assertThat(estado.getMoroso()).isTrue();
        assertThat(estado.getIdMoroso()).isEqualTo(ID_MOROSO);
        assertThat(estado.getFecha()).isEqualTo(FECHA);
        assertThat(estado.getTiposDeuda()).singleElement()
                .satisfies(d -> assertThat(d.getDeuda()).isEqualByComparingTo("99.90"));
    }

    @Test
    void altaConTipo2ConservaTipo2YAgregaTipo1() {
        MorosidadMoroso cabecera = cabecera();
        MorosidadExtension ext2 = ext((short) 2, "1.00");
        MorosidadExtension ext1 = ext((short) 1, "50.00");
        when(morosoGateway.findByAlumno(ALUMNO)).thenReturn(List.of(cabecera));
        when(extensionGateway.findByIdMoroso(ID_MOROSO)).thenReturn(List.of(ext2), List.of(ext2, ext1));

        MorosidadAlumnoEstado estado = useCase.apply(ALUMNO, true, 70001, new BigDecimal("50.00"));

        verify(morosoGateway, never()).create(any(), any(), any());
        verify(extensionGateway).create(eq(ID_MOROSO), eq((short) 1), any());
        assertThat(estado.getMoroso()).isTrue();
        assertThat(estado.getTiposDeuda()).extracting("tipoDeuda")
                .containsExactly((short) 2, (short) 1);
    }

    @Test
    void bajaSoloTipo1EliminaExtYCabecera() {
        MorosidadMoroso cabecera = cabecera();
        when(morosoGateway.findByAlumno(ALUMNO)).thenReturn(List.of(cabecera));
        when(extensionGateway.findByIdMoroso(ID_MOROSO)).thenReturn(List.of(ext((short) 1, "50.00")));

        MorosidadAlumnoEstado estado = useCase.apply(ALUMNO, false, null, null);

        verify(extensionGateway).delete(ID_MOROSO, (short) 1);
        verify(morosoGateway).delete(ID_MOROSO);
        assertThat(estado.getMoroso()).isFalse();
        assertThat(estado.getIdMoroso()).isNull();
        assertThat(estado.getFecha()).isNull();
        assertThat(estado.getTiposDeuda()).isEmpty();
    }

    @Test
    void bajaConTipo1YTipo2SoloEliminaTipo1YConservaCabecera() {
        MorosidadMoroso cabecera = cabecera();
        MorosidadExtension ext1 = ext((short) 1, "50.00");
        MorosidadExtension ext2 = ext((short) 2, "1.00");
        when(morosoGateway.findByAlumno(ALUMNO)).thenReturn(List.of(cabecera));
        when(extensionGateway.findByIdMoroso(ID_MOROSO)).thenReturn(List.of(ext1, ext2));

        MorosidadAlumnoEstado estado = useCase.apply(ALUMNO, false, null, null);

        verify(extensionGateway).delete(ID_MOROSO, (short) 1);
        verify(morosoGateway, never()).delete(any());
        assertThat(estado.getMoroso()).isTrue();
        assertThat(estado.getIdMoroso()).isEqualTo(ID_MOROSO);
        assertThat(estado.getTiposDeuda()).singleElement()
                .satisfies(d -> assertThat(d.getTipoDeuda()).isEqualTo((short) 2));
    }

    @Test
    void bajaSoloTipo2NoBorraNada() {
        MorosidadMoroso cabecera = cabecera();
        MorosidadExtension ext2 = ext((short) 2, "1.00");
        when(morosoGateway.findByAlumno(ALUMNO)).thenReturn(List.of(cabecera));
        when(extensionGateway.findByIdMoroso(ID_MOROSO)).thenReturn(List.of(ext2));

        MorosidadAlumnoEstado estado = useCase.apply(ALUMNO, false, null, null);

        verify(extensionGateway, never()).delete(any(), any());
        verify(morosoGateway, never()).delete(any());
        assertThat(estado.getMoroso()).isTrue();
        assertThat(estado.getTiposDeuda()).singleElement()
                .satisfies(d -> assertThat(d.getTipoDeuda()).isEqualTo((short) 2));
    }

    @Test
    void bajaSinCabeceraEsIdempotente() {
        when(morosoGateway.findByAlumno(ALUMNO)).thenReturn(List.of());

        MorosidadAlumnoEstado estado = useCase.apply(ALUMNO, false, null, null);

        verifyNoInteractions(extensionGateway);
        verify(morosoGateway, never()).delete(any());
        assertThat(estado.getMoroso()).isFalse();
        assertThat(estado.getAlumno()).isEqualTo(ALUMNO);
        assertThat(estado.getTiposDeuda()).isEmpty();
    }

    @Test
    void exigeDeudaAlMarcarYNoTransaccionAlCrear() {
        when(morosoGateway.findByAlumno(ALUMNO)).thenReturn(List.of());
        assertThatThrownBy(() -> useCase.apply(ALUMNO, true, 70001, null))
                .isInstanceOf(MorosidadAlumnoException.class)
                .hasMessageContaining("deuda");
        assertThatThrownBy(() -> useCase.apply(ALUMNO, true, null, BigDecimal.ONE))
                .isInstanceOf(MorosidadAlumnoException.class)
                .hasMessageContaining("nroTransaccion");
        verify(morosoGateway, never()).create(any(), any(), any());
    }

    @Test
    void alumnoInexistenteLanzaExcepcionDeNegocio() {
        when(alumnoGateway.existsAlumno(999)).thenReturn(false);

        assertThatThrownBy(() -> useCase.apply(999, true, 70001, BigDecimal.ONE))
                .isInstanceOf(MorosidadAlumnoException.class)
                .hasMessageContaining("999");
    }

    @Test
    void altaExistenteNoExigeNroTransaccion() {
        MorosidadMoroso cabecera = cabecera();
        MorosidadExtension ext1 = ext((short) 1, "50.00");
        when(morosoGateway.findByAlumno(ALUMNO)).thenReturn(List.of(cabecera));
        when(extensionGateway.findByIdMoroso(ID_MOROSO)).thenReturn(List.of(ext1), List.of(ext1));

        MorosidadAlumnoEstado estado = useCase.apply(ALUMNO, true, null, new BigDecimal("50.00"));

        assertThat(estado.getMoroso()).isTrue();
        verify(extensionGateway).update(ID_MOROSO, (short) 1, new BigDecimal("50.00"));
    }

    private MorosidadMoroso cabecera() {
        return MorosidadMoroso.builder()
                .idMoroso(ID_MOROSO).alumno(ALUMNO).nroTransaccion(ID_MOROSO).fecha(FECHA).build();
    }

    private MorosidadExtension ext(short tipoDeuda, String deuda) {
        return MorosidadExtension.builder()
                .tipoDeuda(tipoDeuda).deuda(new BigDecimal(deuda)).build();
    }
}

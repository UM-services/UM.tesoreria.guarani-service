package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.client.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.PropuestaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.PropuestaResponsableAcademicaResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.PropuestaTipoResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.ResponsableAcademicaResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.ports.in.FindPropuestaGuaraniUseCase;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AlumnoPropuestaAdapterTest {

    @Mock
    private FindPropuestaGuaraniUseCase findPropuestaGuaraniUseCase;

    @InjectMocks
    private AlumnoPropuestaAdapter adapter;

    @Test
    void mapsPropuestaTipoYResponsablesAcademicas() {
        when(findPropuestaGuaraniUseCase.findByPropuestaId(3)).thenReturn(Optional.of(PropuestaGuarani.builder()
                .propuesta(3).nombre("Licenciatura").nombreAbreviado("Lic").codigo("L")
                .propuestaTipo(204).propuestaTipoRel(PropuestaTipoResumen.builder()
                        .propuestaTipo(204).descripcion("Preuniversitario").build())
                .responsablesAcademicas(List.of(PropuestaResponsableAcademicaResumen.builder()
                        .propuesta(3).responsableAcademica(5)
                        .responsableAcademicaRel(ResponsableAcademicaResumen.builder()
                                .responsableAcademica(5).nombre("Facultad").codigo("FCE").build())
                        .informaAraucanoCodigoUa("S")
                        .build()))
                .build()));

        var resultado = adapter.findByPropuestaId(3).orElseThrow();

        assertThat(resultado.getPropuesta()).isEqualTo(3);
        assertThat(resultado.getNombre()).isEqualTo("Licenciatura");
        assertThat(resultado.getPropuestaTipoRel().getDescripcion()).isEqualTo("Preuniversitario");
        assertThat(resultado.getResponsablesAcademicas()).hasSize(1);
        assertThat(resultado.getResponsablesAcademicas().getFirst().getResponsableAcademica()).isEqualTo(5);
        assertThat(resultado.getResponsablesAcademicas().getFirst().getPropuestaRel()).isNull();
        assertThat(resultado.getResponsablesAcademicas().getFirst().getResponsableAcademicaRel().getNombre()).isEqualTo("Facultad");
    }

    @Test
    void returnsEmptyWhenThePropuestaDoesNotExistOrIdIsNull() {
        when(findPropuestaGuaraniUseCase.findByPropuestaId(99)).thenReturn(Optional.empty());

        assertThat(adapter.findByPropuestaId(99)).isEmpty();
        assertThat(adapter.findByPropuestaId(null)).isEmpty();
        verify(findPropuestaGuaraniUseCase).findByPropuestaId(99);
        verifyNoMoreInteractions(findPropuestaGuaraniUseCase);
    }
}

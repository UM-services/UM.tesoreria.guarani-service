package um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.client.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.in.GetAlumnosByNroDocumentoUseCase;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArancelAlumnoAdapterTest {

    @Mock
    private GetAlumnosByNroDocumentoUseCase getAlumnosByNroDocumentoUseCase;

    @InjectMocks
    private ArancelAlumnoAdapter adapter;

    @Test
    void mapsTheFieldsNeededByArancel() {
        when(getAlumnosByNroDocumentoUseCase.getByNroDocumento("48396723")).thenReturn(List.of(
                AlumnoGuarani.builder().alumno(1).persona(205530).planVersion(215).ubicacion(1).build(),
                AlumnoGuarani.builder().alumno(2).persona(205531).planVersion(216).ubicacion(2).build()));

        var resultado = adapter.findByDocumento("48396723");

        assertThat(resultado).hasSize(2);
        assertThat(resultado.get(0).getAlumno()).isEqualTo(1);
        assertThat(resultado.get(0).getPersona()).isEqualTo(205530);
        assertThat(resultado.get(0).getPlanVersion()).isEqualTo(215);
        assertThat(resultado.get(0).getUbicacion()).isEqualTo(1);
        assertThat(resultado.get(1).getAlumno()).isEqualTo(2);
    }

    @Test
    void returnsEmptyWhenThePortReturnsNoAlumnos() {
        when(getAlumnosByNroDocumentoUseCase.getByNroDocumento("999")).thenReturn(List.of());

        assertThat(adapter.findByDocumento("999")).isEmpty();
    }
}

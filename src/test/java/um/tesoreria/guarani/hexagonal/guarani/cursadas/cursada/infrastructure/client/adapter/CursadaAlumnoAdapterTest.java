package um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.infrastructure.client.adapter;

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
class CursadaAlumnoAdapterTest {

    @Mock
    private GetAlumnosByNroDocumentoUseCase getAlumnosByNroDocumentoUseCase;

    @InjectMocks
    private CursadaAlumnoAdapter adapter;

    @Test
    void mapsAlumnoIdsAndDiscardsPersonasWithoutAlumno() {
        when(getAlumnosByNroDocumentoUseCase.getByNroDocumento("48396723")).thenReturn(List.of(
                AlumnoGuarani.builder().alumno(1).persona(4500).build(),
                AlumnoGuarani.builder().persona(4600).build(),
                AlumnoGuarani.builder().alumno(2).persona(4500).build()));

        assertThat(adapter.findAlumnoIdsByNroDocumento("48396723")).containsExactly(1, 2);
    }

    @Test
    void returnsEmptyWhenThereAreNoAlumnos() {
        when(getAlumnosByNroDocumentoUseCase.getByNroDocumento("999")).thenReturn(List.of());

        assertThat(adapter.findAlumnoIdsByNroDocumento("999")).isEmpty();
    }
}

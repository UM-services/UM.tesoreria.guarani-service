package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.client.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPropuesta;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.CreatePersonalesResult;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.PersonaCore;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.client.AlumnoGuaraniClient;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.client.dto.CreatePersonalesResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreatePreuniversitarioAdapterTest {

    @Mock
    private AlumnoGuaraniClient alumnoGuaraniClient;

    private CreatePreuniversitarioAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new CreatePreuniversitarioAdapter(alumnoGuaraniClient, new CreatePersonalesResponseMapper());
    }

    @Test
    void sendsTheMappedPersonalesResponseToCoreAndReturnsTheCreatedAlumno() {
        var personales = CreatePersonalesResult.builder()
                .result(true)
                .alumnoGuarani(AlumnoGuarani.builder().alumno(1).persona(4500).propuesta(3).build())
                .propuestaGuarani(AlumnoPropuesta.builder().propuesta(3).nombre("Licenciatura").build())
                .persona(PersonaCore.builder().uniqueId(99L).build())
                .build();
        var creado = AlumnoGuarani.builder().alumno(2).persona(4500).build();
        when(alumnoGuaraniClient.createPreuniversitario(any(CreatePersonalesResponse.class))).thenReturn(creado);

        var resultado = adapter.createPreuniversitario(personales);

        ArgumentCaptor<CreatePersonalesResponse> captor = ArgumentCaptor.forClass(CreatePersonalesResponse.class);
        verify(alumnoGuaraniClient).createPreuniversitario(captor.capture());
        assertThat(captor.getValue().getResult()).isTrue();
        assertThat(captor.getValue().getAlumnoGuarani().getAlumno()).isEqualTo(1);
        assertThat(captor.getValue().getPropuestaGuarani().getNombre()).isEqualTo("Licenciatura");
        assertThat(captor.getValue().getPersona().getUniqueId()).isEqualTo(99L);
        assertThat(resultado).contains(creado);
    }

    @Test
    void returnsEmptyWhenCoreDoesNotReturnAnAlumno() {
        when(alumnoGuaraniClient.createPreuniversitario(any(CreatePersonalesResponse.class))).thenReturn(null);

        assertThat(adapter.createPreuniversitario(CreatePersonalesResult.builder().result(true).build())).isEmpty();
    }
}

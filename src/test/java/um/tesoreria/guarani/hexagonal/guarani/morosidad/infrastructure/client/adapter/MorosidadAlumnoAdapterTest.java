package um.tesoreria.guarani.hexagonal.guarani.morosidad.infrastructure.client.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.in.FindAlumnoGuaraniUseCase;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MorosidadAlumnoAdapterTest {

    @Mock
    private FindAlumnoGuaraniUseCase findAlumnoGuaraniUseCase;

    @InjectMocks
    private MorosidadAlumnoAdapter adapter;

    @Test
    void returnsTrueWhenTheAlumnoExists() {
        when(findAlumnoGuaraniUseCase.findByAlumnoId(4353))
                .thenReturn(Optional.of(AlumnoGuarani.builder().alumno(4353).build()));

        assertThat(adapter.existsAlumno(4353)).isTrue();
    }

    @Test
    void returnsFalseWhenTheAlumnoDoesNotExist() {
        when(findAlumnoGuaraniUseCase.findByAlumnoId(999)).thenReturn(Optional.empty());

        assertThat(adapter.existsAlumno(999)).isFalse();
    }
}

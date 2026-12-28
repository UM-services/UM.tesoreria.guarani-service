package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPropuesta;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPropuestaResponsableAcademica;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.CreatePersonalesResult;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.PersonaCore;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.in.CreatePersonalesByNroDocumentoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.out.CreatePreuniversitarioPort;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreatePreuniversitarioByNroDocumentoUseCaseImplTest {

    private static final String DOCUMENTO = "AA1234567";

    @Mock
    private CreatePersonalesByNroDocumentoUseCase createPersonalesByNroDocumentoUseCase;

    @Mock
    private CreatePreuniversitarioPort createPreuniversitarioPort;

    @InjectMocks
    private CreatePreuniversitarioByNroDocumentoUseCaseImpl useCase;

    @Test
    void sendsCompletePersonalesToCore() {
        var personales = personales(PersonaCore.builder().uniqueId(99L).documentoId(1).build(),
                propuesta(List.of(AlumnoPropuestaResponsableAcademica.builder().responsableAcademica(5).build())));
        var preuniversitario = AlumnoGuarani.builder().alumno(1).build();
        when(createPersonalesByNroDocumentoUseCase.createPersonalesByNroDocumento(DOCUMENTO)).thenReturn(List.of(personales));
        when(createPreuniversitarioPort.createPreuniversitario(personales)).thenReturn(Optional.of(preuniversitario));

        assertThat(useCase.createPreuniversitarioByNroDocumento(DOCUMENTO)).containsExactly(preuniversitario);
    }

    @Test
    void skipsAlumnosWhosePersonalesWereNotCreated() {
        var fallido = CreatePersonalesResult.builder().result(false).alumnoGuarani(alumno()).build();
        when(createPersonalesByNroDocumentoUseCase.createPersonalesByNroDocumento(DOCUMENTO)).thenReturn(List.of(fallido));

        assertThat(useCase.createPreuniversitarioByNroDocumento(DOCUMENTO)).isEmpty();

        verifyNoInteractions(createPreuniversitarioPort);
    }

    @Test
    void skipsAlumnosWithoutAPersonaEvenWhenResultIsTrue() {
        var sinPersona = CreatePersonalesResult.builder().result(true).alumnoGuarani(alumno()).propuestaGuarani(propuesta(List.of())).build();
        when(createPersonalesByNroDocumentoUseCase.createPersonalesByNroDocumento(DOCUMENTO)).thenReturn(List.of(sinPersona));

        assertThat(useCase.createPreuniversitarioByNroDocumento(DOCUMENTO)).isEmpty();

        verifyNoInteractions(createPreuniversitarioPort);
    }

    @Test
    void skipsAlumnosWithoutAcademicResponsibleBecauseCoreCannotResolveIt() {
        var sinResponsable = personales(PersonaCore.builder().uniqueId(99L).build(), propuesta(List.of()));
        when(createPersonalesByNroDocumentoUseCase.createPersonalesByNroDocumento(DOCUMENTO)).thenReturn(List.of(sinResponsable));

        assertThat(useCase.createPreuniversitarioByNroDocumento(DOCUMENTO)).isEmpty();

        verifyNoInteractions(createPreuniversitarioPort);
    }

    @Test
    void keepsProcessingTheRestWhenCoreFailsForOneAlumno() {
        var ok = personales(PersonaCore.builder().uniqueId(99L).build(),
                propuesta(List.of(AlumnoPropuestaResponsableAcademica.builder().responsableAcademica(5).build())));
        when(createPersonalesByNroDocumentoUseCase.createPersonalesByNroDocumento(DOCUMENTO)).thenReturn(List.of(ok));
        when(createPreuniversitarioPort.createPreuniversitario(any(CreatePersonalesResult.class)))
                .thenThrow(new IllegalStateException("core caído"));

        assertThat(useCase.createPreuniversitarioByNroDocumento(DOCUMENTO)).isEmpty();

        verify(createPreuniversitarioPort).createPreuniversitario(ok);
    }

    private CreatePersonalesResult personales(PersonaCore persona, AlumnoPropuesta propuesta) {
        return CreatePersonalesResult.builder()
                .result(true)
                .alumnoGuarani(alumno())
                .persona(persona)
                .propuestaGuarani(propuesta)
                .build();
    }

    private AlumnoGuarani alumno() {
        return AlumnoGuarani.builder().alumno(1).persona(4500).propuesta(3).build();
    }

    private AlumnoPropuesta propuesta(List<AlumnoPropuestaResponsableAcademica> responsables) {
        return AlumnoPropuesta.builder().propuesta(3).responsablesAcademicas(responsables).build();
    }
}

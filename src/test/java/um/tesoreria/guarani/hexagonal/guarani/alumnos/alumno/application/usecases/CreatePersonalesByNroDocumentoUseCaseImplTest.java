package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPersona;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPropuesta;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPropuestaResponsableAcademica;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.CreatePersonalesResult;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.PersonaCore;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.in.GetAlumnosByNroDocumentoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.out.AlumnoPropuestaGateway;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.out.CreatePersonalesPort;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreatePersonalesByNroDocumentoUseCaseImplTest {

    private static final Integer PROPUESTA = 3;
    private static final String DOCUMENTO = "AA1234567";

    @Mock
    private GetAlumnosByNroDocumentoUseCase getAlumnosByNroDocumentoUseCase;

    @Mock
    private CreatePersonalesPort createPersonalesPort;

    @Mock
    private AlumnoPropuestaGateway alumnoPropuestaGateway;

    @InjectMocks
    private CreatePersonalesByNroDocumentoUseCaseImpl useCase;

    @Test
    void enrichesOnlyTheResponsesCoreCreated() {
        var ok = alumno(1);
        var fallado = alumno(2);
        when(getAlumnosByNroDocumentoUseCase.getByNroDocumento(DOCUMENTO)).thenReturn(List.of(ok, fallado));
        when(createPersonalesPort.createPersonales(ok)).thenReturn(creado());
        when(createPersonalesPort.createPersonales(fallado)).thenReturn(noCreado());
        when(alumnoPropuestaGateway.findByPropuestaId(PROPUESTA)).thenReturn(Optional.of(propuestaConResponsable()));

        List<CreatePersonalesResult> responses = useCase.createPersonalesByNroDocumento(DOCUMENTO);

        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).getPropuestaGuarani()).isNotNull();
        assertThat(responses.get(1).getPropuestaGuarani()).isNull();
        verify(alumnoPropuestaGateway, times(1)).findByPropuestaId(PROPUESTA);
    }

    @Test
    void keepsResponsesWithoutPersonasSoTheCallerCanReportThem() {
        var alumno = alumno(1);
        when(getAlumnosByNroDocumentoUseCase.getByNroDocumento(DOCUMENTO)).thenReturn(List.of(alumno));
        when(createPersonalesPort.createPersonales(alumno)).thenReturn(noCreado());

        assertThat(useCase.createPersonalesByNroDocumento(DOCUMENTO)).singleElement().satisfies(response -> {
            assertThat(response.esCreado()).isFalse();
            assertThat(response.getPersona()).isNull();
        });

        verifyNoInteractionsDePropuesta();
    }

    @Test
    void returnsTheCorePersonaSoTheCallerCanReadPrefijoAndPosfijo() {
        var alumno = alumno(1);
        var respuesta = creado();
        respuesta.getPersona().setNumeroPrefijo("AA");
        respuesta.getPersona().setNumeroPosfijo("");
        when(getAlumnosByNroDocumentoUseCase.getByNroDocumento(DOCUMENTO)).thenReturn(List.of(alumno));
        when(createPersonalesPort.createPersonales(alumno)).thenReturn(respuesta);
        when(alumnoPropuestaGateway.findByPropuestaId(PROPUESTA)).thenReturn(Optional.of(propuestaConResponsable()));

        List<CreatePersonalesResult> responses = useCase.createPersonalesByNroDocumento(DOCUMENTO);

        assertThat(responses.get(0).getPersona().getNumeroPrefijo()).isEqualTo("AA");
        assertThat(responses.get(0).getPersona().getUniqueId()).isEqualTo(99L);
    }

    private void verifyNoInteractionsDePropuesta() {
        verify(alumnoPropuestaGateway, times(0)).findByPropuestaId(any());
    }

    private AlumnoGuarani alumno(int id) {
        return AlumnoGuarani.builder()
                .alumno(id)
                .persona(4500 + id)
                .propuesta(PROPUESTA)
                .personaRel(AlumnoPersona.builder().persona(4500 + id).numeroPrefijo("AA").numeroPosfijo("").build())
                .build();
    }

    private CreatePersonalesResult creado() {
        return CreatePersonalesResult.builder()
                .result(true)
                .alumnoGuarani(alumno(1))
                .persona(PersonaCore.builder()
                        .uniqueId(99L)
                        .documentoId(1)
                        .numeroPrefijo("AA")
                        .numeroPosfijo("")
                        .guaraniPersona(4501L)
                        .build())
                .build();
    }

    private CreatePersonalesResult noCreado() {
        return CreatePersonalesResult.builder().result(false).alumnoGuarani(alumno(2)).build();
    }

    private AlumnoPropuesta propuestaConResponsable() {
        return AlumnoPropuesta.builder()
                .propuesta(PROPUESTA)
                .responsablesAcademicas(List.of(AlumnoPropuestaResponsableAcademica.builder()
                        .propuesta(PROPUESTA).responsableAcademica(5).build()))
                .build();
    }
}

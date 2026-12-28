package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.out.AlumnoGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.persistence.entity.AlumnoGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.persistence.mapper.AlumnoGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.persistence.repository.JpaAlumnoGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.ports.in.FindPersonaGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.model.PersonaDocumentoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.ports.in.FindPersonaDocumentosByNroDocumentoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.ports.in.GetAllPropuestasUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.ports.in.FindPropuestaAspiraResumenByPropuestaInUseCase;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaAlumnoGuaraniRepositoryAdapterTest {

    private static final Integer PERSONA = 4500;
    private static final String DOCUMENTO_CON_LETRAS = "AA1234567";

    @Mock
    private JpaAlumnoGuaraniRepository jpaAlumnoGuaraniRepository;

    @Mock
    private AlumnoGuaraniMapper mapper;

    @Mock
    private FindPersonaGuaraniUseCase findPersonaGuaraniUseCase;

    @Mock
    private FindPersonaDocumentosByNroDocumentoUseCase findPersonaDocumentosByNroDocumentoUseCase;

    @Mock
    private GetAllPropuestasUseCase getAllPropuestasUseCase;

    @Mock
    private FindPropuestaAspiraResumenByPropuestaInUseCase findPropuestaAspiraResumenByPropuestaInUseCase;

    @InjectMocks
    private JpaAlumnoGuaraniRepositoryAdapter adapter;

    @Test
    void usesTheDocumentsFromThePersonaDocumentoPort() {
        when(findPersonaDocumentosByNroDocumentoUseCase.findByNroDocumento(DOCUMENTO_CON_LETRAS))
                .thenReturn(List.of(documento()));
        when(jpaAlumnoGuaraniRepository.findAllByPersonaIn(anyCollection())).thenReturn(List.of(alumno()));
        when(mapper.toDomain(any(AlumnoGuaraniEntity.class)))
                .thenReturn(AlumnoGuarani.builder().alumno(1).persona(PERSONA).build());
        when(findPersonaGuaraniUseCase.findByPersonaId(PERSONA))
                .thenReturn(Optional.of(PersonaGuarani.builder().persona(PERSONA).apellido("Perez").build()));

        List<AlumnoGuarani> result = adapter.findAllByNroDocumento(DOCUMENTO_CON_LETRAS);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPersonaRel()).isNotNull();
        assertThat(result.get(0).getPersonaRel().getApellido()).isEqualTo("Perez");
        assertThat(personasConsultadas()).containsExactly(PERSONA);
    }

    @Test
    void returnsEmptyWhenTheDocumentPortReturnsNoDocuments() {
        when(findPersonaDocumentosByNroDocumentoUseCase.findByNroDocumento("ABC")).thenReturn(List.of());

        assertThat(adapter.findAllByNroDocumento("ABC")).isEmpty();

        verifyNoInteractions(jpaAlumnoGuaraniRepository);
    }

    @Test
    void fallsBackToPersonaWhenNoAlumnosFoundForPersona() {
        when(findPersonaDocumentosByNroDocumentoUseCase.findByNroDocumento(DOCUMENTO_CON_LETRAS))
                .thenReturn(List.of(documento()));
        when(jpaAlumnoGuaraniRepository.findAllByPersonaIn(anyCollection())).thenReturn(List.of());
        when(findPersonaGuaraniUseCase.findByPersonaId(PERSONA))
                .thenReturn(Optional.of(PersonaGuarani.builder().persona(PERSONA).apellido("Perez").build()));

        List<AlumnoGuarani> result = adapter.findAllByNroDocumento(DOCUMENTO_CON_LETRAS);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPersona()).isEqualTo(PERSONA);
        assertThat(result.get(0).getPersonaRel()).isNotNull();
        assertThat(result.get(0).getPersonaRel().getApellido()).isEqualTo("Perez");
    }

    private Collection<Integer> personasConsultadas() {
        ArgumentCaptor<Collection<Integer>> captor = ArgumentCaptor.forClass(Collection.class);
        verify(jpaAlumnoGuaraniRepository).findAllByPersonaIn(captor.capture());
        return captor.getValue();
    }

    private PersonaDocumentoGuarani documento() {
        return PersonaDocumentoGuarani.builder()
                .documento(10)
                .persona(PERSONA)
                .nroDocumento(DOCUMENTO_CON_LETRAS)
                .build();
    }

    private AlumnoGuaraniEntity alumno() {
        return AlumnoGuaraniEntity.builder()
                .alumno(1)
                .persona(PERSONA)
                .build();
    }
}

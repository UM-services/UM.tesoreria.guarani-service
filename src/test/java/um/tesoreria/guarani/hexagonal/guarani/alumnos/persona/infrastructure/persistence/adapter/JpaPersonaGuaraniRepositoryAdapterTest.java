package um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.infrastructure.persistence.entity.PersonaGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.infrastructure.persistence.mapper.PersonaGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.infrastructure.persistence.repository.JpaPersonaGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaContacto.domain.model.PersonaContactoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaContacto.domain.ports.in.GetPersonaContactosByPersonaUseCase;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.model.PersonaDocumentoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.model.TipoDocumentoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.ports.in.FindPersonaDocumentoGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.domain.model.RequisitoPresentadoTipoResumen;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.domain.model.RequisitoPresentadoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.domain.model.RequisitoPresentadoRequisito;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.domain.ports.in.FindRequisitosPresentadosByPersonaUseCase;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaPersonaGuaraniRepositoryAdapterTest {

    @Mock
    private JpaPersonaGuaraniRepository repository;
    @Mock
    private PersonaGuaraniMapper mapper;
    @Mock
    private FindPersonaDocumentoGuaraniUseCase findPersonaDocumentoGuaraniUseCase;
    @Mock
    private GetPersonaContactosByPersonaUseCase getPersonaContactosByPersonaUseCase;
    @Mock
    private FindRequisitosPresentadosByPersonaUseCase findRequisitosPresentadosByPersonaUseCase;
    @InjectMocks
    private JpaPersonaGuaraniRepositoryAdapter adapter;

    @Test
    void enrichesDocumentoContactosAndRequisitosFromTheirOwnerSlices() {
        var entity = PersonaGuaraniEntity.builder().persona(4500).build();
        var domain = PersonaGuarani.builder().persona(4500).documentoPrincipal(10).build();
        when(repository.findById(4500)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(findPersonaDocumentoGuaraniUseCase.findByDocumento(10)).thenReturn(Optional.of(
                PersonaDocumentoGuarani.builder().documento(10).persona(4500).nroDocumento("48396723")
                        .tipoDocumentoRel(TipoDocumentoResumen.builder().tipoDocumento((short) 1).descripcion("DNI")
                                .descAbreviada("DNI").ordenPrincipal(1).habilitaInscripcion("1").tipoDeDato("N")
                                .puedeEliminarse("0").expRegularValidacion("R").expRegularMensaje("M").build())
                        .build()));
        when(getPersonaContactosByPersonaUseCase.getByPersona(4500)).thenReturn(List.of(
                PersonaContactoGuarani.builder().personaContacto(1).persona(4500).email("a@b.com").build()));
        when(findRequisitosPresentadosByPersonaUseCase.findByPersona(4500)).thenReturn(List.of(
                RequisitoPresentadoGuarani.builder().requisitoPresentado(2).persona(4500).requisito(10)
                        .requisitoRel(RequisitoPresentadoRequisito.builder().requisito(10).nombre("Título")
                                .requisitoTipo(4).requisitoTipoRel(RequisitoPresentadoTipoResumen.builder()
                                        .requisitoTipo(4).nombre("Secundario").descripcion("Estudios")
                                        .regla(1).publico("S").icono("id").build())
                                .build())
                        .build()));

        var result = adapter.findByPersonaId(4500).orElseThrow();

        assertThat(result.getDocumentoPrincipalRel().getNroDocumento()).isEqualTo("48396723");
        assertThat(result.getDocumentoPrincipalRel().getTipoDocumentoRel().getDescripcion()).isEqualTo("DNI");
        assertThat(result.getContactos()).singleElement().satisfies(c -> assertThat(c.getEmail()).isEqualTo("a@b.com"));
        assertThat(result.getRequisitosPresentados()).singleElement().satisfies(r -> {
            assertThat(r.getRequisitoRel().getNombre()).isEqualTo("Título");
            assertThat(r.getRequisitoRel().getRequisitoTipoRel().getNombre()).isEqualTo("Secundario");
            assertThat(r.getRequisitoRel().getRequisitoTipoRel().getRegla()).isEqualTo(1);
        });
    }

    @Test
    void keepsTheBaseModelWhenRelatedDataIsMissing() {
        var entity = PersonaGuaraniEntity.builder().persona(4501).build();
        var domain = PersonaGuarani.builder().persona(4501).documentoPrincipal(99).build();
        when(repository.findById(4501)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(findPersonaDocumentoGuaraniUseCase.findByDocumento(99)).thenReturn(Optional.empty());
        when(getPersonaContactosByPersonaUseCase.getByPersona(4501)).thenReturn(List.of());
        when(findRequisitosPresentadosByPersonaUseCase.findByPersona(4501)).thenReturn(List.of());

        var result = adapter.findByPersonaId(4501).orElseThrow();

        assertThat(result.getDocumentoPrincipalRel()).isNull();
        assertThat(result.getContactos()).isEmpty();
        assertThat(result.getRequisitosPresentados()).isEmpty();
    }

    @Test
    void doesNotLookupDocumentoWhenPersonaHasNoDocumentoAndHandlesMissingPersona() {
        var entity = PersonaGuaraniEntity.builder().persona(4502).build();
        var domain = PersonaGuarani.builder().persona(4502).build();
        when(repository.findById(4502)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(getPersonaContactosByPersonaUseCase.getByPersona(4502)).thenReturn(List.of());
        when(findRequisitosPresentadosByPersonaUseCase.findByPersona(4502)).thenReturn(List.of());

        var result = adapter.findByPersonaId(4502).orElseThrow();

        assertThat(result.getDocumentoPrincipalRel()).isNull();
        assertThat(result.getContactos()).isEmpty();
        assertThat(result.getRequisitosPresentados()).isEmpty();
        verifyNoInteractions(findPersonaDocumentoGuaraniUseCase);
        when(repository.findById(999)).thenReturn(Optional.empty());
        assertThat(adapter.findByPersonaId(999)).isEmpty();
    }
}

package um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.model.PersonaDocumentoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.infrastructure.persistence.entity.PersonaDocumentoGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.infrastructure.persistence.mapper.PersonaDocumentoGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.infrastructure.persistence.repository.JpaPersonaDocumentoGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.tipoDocumento.domain.model.TipoDocumentoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.tipoDocumento.domain.ports.in.GetAllTipoDocumentosUseCase;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaPersonaDocumentoGuaraniRepositoryAdapterTest {

    @Mock
    private JpaPersonaDocumentoGuaraniRepository repository;
    @Mock
    private PersonaDocumentoGuaraniMapper mapper;
    @Mock
    private GetAllTipoDocumentosUseCase getAllTipoDocumentosUseCase;
    @InjectMocks
    private JpaPersonaDocumentoGuaraniRepositoryAdapter adapter;

    @Test
    void enrichesTheTipoDocumentoFromItsOwnerSlice() {
        var entity = PersonaDocumentoGuaraniEntity.builder().documento(10).build();
        var domain = PersonaDocumentoGuarani.builder().documento(10).tipoDocumento((short) 1).nroDocumento("48396723").build();
        when(repository.findById(10)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(getAllTipoDocumentosUseCase.getAll()).thenReturn(List.of(TipoDocumentoGuarani.builder()
                .tipoDocumento((short) 1).descripcion("DNI").descAbreviada("DNI").ordenPrincipal(1)
                .habilitaInscripcion("S").tipoDeDato("N").puedeEliminarse("N")
                .expRegularValidacion("^[0-9]+$").expRegularMensaje("Solo números").build()));

        var result = adapter.findByDocumento(10).orElseThrow();

        assertThat(result.getTipoDocumentoRel()).isNotNull();
        assertThat(result.getTipoDocumentoRel().getTipoDocumento()).isEqualTo((short) 1);
        assertThat(result.getTipoDocumentoRel().getDescripcion()).isEqualTo("DNI");
        assertThat(result.getTipoDocumentoRel().getExpRegularValidacion()).isEqualTo("^[0-9]+$");
        assertThat(result.getNroDocumento()).isEqualTo("48396723");
    }

    @Test
    void leavesTheSummaryNullAndSearchesByNroAndDigitos() {
        var entity = PersonaDocumentoGuaraniEntity.builder().documento(10).build();
        var domain = PersonaDocumentoGuarani.builder().documento(10).tipoDocumento((short) 99).build();
        when(repository.findAllByNroDocumento("ABC")).thenReturn(List.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(getAllTipoDocumentosUseCase.getAll()).thenReturn(List.of());

        assertThat(adapter.findAllByNroDocumento("ABC").getFirst().getTipoDocumentoRel()).isNull();

        when(repository.findAllByDigitosNroDocumento("123")).thenReturn(List.of(entity));
        assertThat(adapter.findAllByDigitosNroDocumento("123")).containsExactly(domain);
    }
}

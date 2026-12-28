package um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.domain.model.RequisitoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.infrastructure.persistence.entity.RequisitoGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.infrastructure.persistence.mapper.RequisitoGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.infrastructure.persistence.repository.JpaRequisitoGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoTipo.domain.model.RequisitoTipoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoTipo.domain.ports.in.GetAllRequisitoTiposUseCase;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaRequisitoGuaraniRepositoryAdapterTest {

    @Mock
    private JpaRequisitoGuaraniRepository repository;
    @Mock
    private RequisitoGuaraniMapper mapper;
    @Mock
    private GetAllRequisitoTiposUseCase getAllRequisitoTiposUseCase;
    @InjectMocks
    private JpaRequisitoGuaraniRepositoryAdapter adapter;

    @Test
    void enrichesTheRequisitoTipoFromItsOwnerSlice() {
        var entity = RequisitoGuaraniEntity.builder().requisito(1).build();
        var domain = RequisitoGuarani.builder().requisito(1).requisitoTipo(4).build();
        when(repository.findById(1)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(getAllRequisitoTiposUseCase.getAll()).thenReturn(List.of(RequisitoTipoGuarani.builder()
                .requisitoTipo(4).nombre("DNI").descripcion("Documento").regla(1).publico("S")
                .icono("id").build()));

        var result = adapter.findByRequisitoId(1).orElseThrow();

        assertThat(result.getRequisitoTipoRel().getRequisitoTipo()).isEqualTo(4);
        assertThat(result.getRequisitoTipoRel().getNombre()).isEqualTo("DNI");
        assertThat(result.getRequisitoTipoRel().getRegla()).isEqualTo(1);
        assertThat(result.getRequisitoTipoRel().getPublico()).isEqualTo("S");
        assertThat(result.getRequisitoTipoRel().getIcono()).isEqualTo("id");
    }

    @Test
    void leavesTheSummaryNullWhenThereIsNoMatch() {
        var entity = RequisitoGuaraniEntity.builder().requisito(2).build();
        var domain = RequisitoGuarani.builder().requisito(2).requisitoTipo(99).build();
        when(repository.findById(2)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(getAllRequisitoTiposUseCase.getAll()).thenReturn(List.of());

        assertThat(adapter.findByRequisitoId(2).orElseThrow().getRequisitoTipoRel()).isNull();
    }

    @Test
    void mapsByTipoAndSkipsLookupWhenThereIsNoTipo() {
        var entity = RequisitoGuaraniEntity.builder().requisito(1).build();
        var domain = RequisitoGuarani.builder().requisito(1).build();
        when(repository.findByRequisitoTipo(4)).thenReturn(List.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        assertThat(adapter.findByRequisitoTipo(4)).containsExactly(domain);
        verifyNoInteractions(getAllRequisitoTiposUseCase);
    }
}

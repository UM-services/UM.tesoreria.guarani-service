package um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacion.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacion.domain.model.UbicacionGuarani;
import um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacion.infrastructure.persistence.entity.UbicacionGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacion.infrastructure.persistence.mapper.UbicacionGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacion.infrastructure.persistence.repository.JpaUbicacionGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacionTipo.domain.model.UbicacionTipoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacionTipo.domain.ports.in.GetAllUbicacionTiposUseCase;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaUbicacionGuaraniRepositoryAdapterTest {

    @Mock
    private JpaUbicacionGuaraniRepository repository;
    @Mock
    private UbicacionGuaraniMapper mapper;
    @Mock
    private GetAllUbicacionTiposUseCase getAllUbicacionTiposUseCase;
    @InjectMocks
    private JpaUbicacionGuaraniRepositoryAdapter adapter;

    @Test
    void enrichesTheUbicacionTipoFromItsOwnerSlice() {
        var entity = UbicacionGuaraniEntity.builder().ubicacion(1).build();
        var domain = UbicacionGuarani.builder().ubicacion(1).ubicacionTipo(3).build();
        when(repository.findById(1)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(getAllUbicacionTiposUseCase.getAll()).thenReturn(List.of(
                UbicacionTipoGuarani.builder().ubicacionTipo(3).nombre("Sede").descripcion("Sede universitaria").build()));

        var result = adapter.findByUbicacionId(1).orElseThrow();

        assertThat(result.getUbicacionTipoRel()).isNotNull();
        assertThat(result.getUbicacionTipoRel().getUbicacionTipo()).isEqualTo(3);
        assertThat(result.getUbicacionTipoRel().getNombre()).isEqualTo("Sede");
        assertThat(result.getUbicacionTipoRel().getDescripcion()).isEqualTo("Sede universitaria");
    }

    @Test
    void leavesTheSummaryNullWhenTheTypeDoesNotExist() {
        var entity = UbicacionGuaraniEntity.builder().ubicacion(2).build();
        var domain = UbicacionGuarani.builder().ubicacion(2).ubicacionTipo(99).build();
        when(repository.findById(2)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(getAllUbicacionTiposUseCase.getAll()).thenReturn(List.of());

        assertThat(adapter.findByUbicacionId(2).orElseThrow().getUbicacionTipoRel()).isNull();
    }

    @Test
    void mapsCollectionsAndSkipsTheLookupWhenThereIsNoType() {
        var entity = UbicacionGuaraniEntity.builder().ubicacion(1).build();
        var domain = UbicacionGuarani.builder().ubicacion(1).build();
        when(repository.findAllByUbicacionTipo(3)).thenReturn(List.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        assertThat(adapter.findAllByUbicacionTipo(3)).containsExactly(domain);
        verifyNoInteractions(getAllUbicacionTiposUseCase);
        when(repository.findById(9)).thenReturn(Optional.empty());
        assertThat(adapter.findByUbicacionId(9)).isEmpty();
    }
}

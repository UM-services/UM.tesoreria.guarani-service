package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.persistence.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.model.MorosoExtGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.persistence.entity.MorosoExtGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.persistence.mapper.MorosoExtGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.persistence.repository.JpaMorosoExtGuaraniRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaMorosoExtGuaraniRepositoryAdapterTest {

    @Mock
    private JpaMorosoExtGuaraniRepository jpaRepository;

    private final MorosoExtGuaraniMapper mapper = new MorosoExtGuaraniMapper();

    private JpaMorosoExtGuaraniRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new JpaMorosoExtGuaraniRepositoryAdapter(jpaRepository, mapper);
    }

    @Test
    void usaClaveCompuestaYMapeaResultados() {
        MorosoExtGuaraniEntity entity = MorosoExtGuaraniEntity.builder()
                .idMorosoExt(56112).tipoDeuda((short) 2).deuda(new BigDecimal("1.00")).build();
        when(jpaRepository.findById(new MorosoExtGuaraniEntity.CompositeId(56112, (short) 2)))
                .thenReturn(Optional.of(entity));
        when(jpaRepository.findAllByIdMorosoExtOrderByTipoDeudaAsc(56112))
                .thenReturn(List.of(entity));

        MorosoExtGuarani domain = adapter.findById(56112, (short) 2).orElseThrow();
        assertThat(domain.getIdMorosoExt()).isEqualTo(56112);
        assertThat(domain.getTipoDeuda()).isEqualTo((short) 2);
        assertThat(domain.getDeuda()).isEqualByComparingTo("1.00");
        assertThat(adapter.findAllByIdMorosoExt(56112)).hasSize(1);
    }

    @Test
    void guardaYEliminaConClaveCompuesta() {
        MorosoExtGuarani domain = MorosoExtGuarani.builder()
                .idMorosoExt(56112).tipoDeuda((short) 1).deuda(BigDecimal.ONE).build();
        when(jpaRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        MorosoExtGuarani result = adapter.save(domain);
        assertThat(result.getIdMorosoExt()).isEqualTo(56112);
        assertThat(result.getTipoDeuda()).isEqualTo((short) 1);
        assertThat(result.getDeuda()).isEqualByComparingTo("1");
        verify(jpaRepository).save(any());

        adapter.deleteById(56112, (short) 1);
        verify(jpaRepository).deleteById(new MorosoExtGuaraniEntity.CompositeId(56112, (short) 1));
        assertThat(mapper.toEntity(null)).isNull();
        assertThat(mapper.toDomain(null)).isNull();
    }
}

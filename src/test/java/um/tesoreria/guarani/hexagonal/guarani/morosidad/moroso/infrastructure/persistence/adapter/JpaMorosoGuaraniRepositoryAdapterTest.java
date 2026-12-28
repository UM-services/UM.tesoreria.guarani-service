package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.persistence.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.model.MorosoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.persistence.entity.MorosoGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.persistence.mapper.MorosoGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.persistence.repository.JpaMorosoGuaraniRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaMorosoGuaraniRepositoryAdapterTest {

    @Mock
    private JpaMorosoGuaraniRepository jpaRepository;

    private final MorosoGuaraniMapper mapper = new MorosoGuaraniMapper();

    private JpaMorosoGuaraniRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new JpaMorosoGuaraniRepositoryAdapter(jpaRepository, mapper);
    }

    @Test
    void mapeaEntidadYConsultaPorAlumno() {
        MorosoGuaraniEntity entity = MorosoGuaraniEntity.builder()
                .idMoroso(56112).alumno(4353).nroTransaccion(56112)
                .fecha(LocalDate.of(2026, 12, 17)).build();
        when(jpaRepository.findById(56112)).thenReturn(Optional.of(entity));
        when(jpaRepository.findAllByAlumnoOrderByIdMorosoAsc(4353)).thenReturn(List.of(entity));

        MorosoGuarani domain = adapter.findById(56112).orElseThrow();
        assertThat(domain.getIdMoroso()).isEqualTo(56112);
        assertThat(domain.getAlumno()).isEqualTo(4353);
        assertThat(adapter.findAllByAlumno(4353)).hasSize(1);
        verify(jpaRepository).findAllByAlumnoOrderByIdMorosoAsc(4353);
    }

    @Test
    void guardaYElimina() {
        MorosoGuarani domain = MorosoGuarani.builder()
                .alumno(4353).nroTransaccion(56112)
                .fecha(LocalDate.of(2026, 12, 17)).build();
        MorosoGuaraniEntity saved = MorosoGuaraniEntity.builder()
                .idMoroso(56160).alumno(4353).nroTransaccion(56112)
                .fecha(LocalDate.of(2026, 12, 17)).build();
        when(jpaRepository.save(org.mockito.ArgumentMatchers.any())).thenReturn(saved);

        MorosoGuarani result = adapter.save(domain);

        assertThat(result.getIdMoroso()).isEqualTo(56160);
        adapter.deleteById(56160);
        verify(jpaRepository).deleteById(56160);
        assertThat(mapper.toEntity(null)).isNull();
        assertThat(mapper.toDomain(null)).isNull();
    }
}

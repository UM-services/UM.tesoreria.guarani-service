package um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.domain.model.RequisitoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.domain.model.RequisitoTipoResumen;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.domain.ports.in.FindRequisitoGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.domain.model.RequisitoPresentadoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.infrastructure.persistence.entity.RequisitoPresentadoGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.infrastructure.persistence.mapper.RequisitoPresentadoMapper;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.infrastructure.persistence.repository.JpaRequisitoPresentadoGuaraniRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaRequisitoPresentadoGuaraniRepositoryAdapterTest {

    @Mock
    private JpaRequisitoPresentadoGuaraniRepository repository;
    @Mock
    private RequisitoPresentadoMapper mapper;
    @Mock
    private FindRequisitoGuaraniUseCase findRequisitoGuaraniUseCase;
    @InjectMocks
    private JpaRequisitoPresentadoGuaraniRepositoryAdapter adapter;

    @Test
    void enrichesTheRequisitoAndItsTipoFromTheOwnerSlices() {
        var entity = RequisitoPresentadoGuaraniEntity.builder().requisitoPresentado(1).build();
        var domain = RequisitoPresentadoGuarani.builder().requisitoPresentado(1).requisito(10).build();
        when(repository.findById(1)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(findRequisitoGuaraniUseCase.findByRequisitoId(10)).thenReturn(Optional.of(RequisitoGuarani.builder()
                .requisito(10).nombre("Título").requisitoTipo(4).requisitoTipoRel(RequisitoTipoResumen.builder()
                        .requisitoTipo(4).nombre("Secundario").descripcion("Estudios").regla(1).publico("S").icono("id").build())
                .requisitoSubordinadoDe(0).descripcion("Desc").regla(1).cacheable(1)
                .requisitoIngreso("N").activo("S").tipoDocumentoDigital("D").requisitoEgreso("N")
                .aplicaABecas("S").build()));

        var result = adapter.findByRequisitoPresentadoId(1).orElseThrow();

        assertThat(result.getRequisitoRel()).isNotNull();
        assertThat(result.getRequisitoRel().getRequisito()).isEqualTo(10);
        assertThat(result.getRequisitoRel().getNombre()).isEqualTo("Título");
        assertThat(result.getRequisitoRel().getRequisitoTipoRel().getNombre()).isEqualTo("Secundario");
        assertThat(result.getRequisitoRel().getRequisitoTipoRel().getRegla()).isEqualTo(1);
        assertThat(result.getRequisitoRel().getAplicaABecas()).isEqualTo("S");
        assertThat(result.getRequisitoRel().getActivo()).isEqualTo("S");
    }

    @Test
    void leavesTheRequisitoNullWhenItDoesNotExist() {
        var entity = RequisitoPresentadoGuaraniEntity.builder().requisitoPresentado(2).build();
        var domain = RequisitoPresentadoGuarani.builder().requisitoPresentado(2).requisito(99).build();
        when(repository.findById(2)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(findRequisitoGuaraniUseCase.findByRequisitoId(99)).thenReturn(Optional.empty());

        assertThat(adapter.findByRequisitoPresentadoId(2).orElseThrow().getRequisitoRel()).isNull();
    }

    @Test
    void mapsPersonaResults() {
        var entity = RequisitoPresentadoGuaraniEntity.builder().requisitoPresentado(3).build();
        var domain = RequisitoPresentadoGuarani.builder().requisitoPresentado(3).persona(4500).build();
        when(repository.findAllByPersona(4500)).thenReturn(List.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        assertThat(adapter.findAllByPersona(4500)).containsExactly(domain);
    }
}

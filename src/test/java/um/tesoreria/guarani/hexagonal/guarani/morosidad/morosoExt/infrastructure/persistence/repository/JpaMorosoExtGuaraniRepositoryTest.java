package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.persistence.repository;

import org.junit.jupiter.api.Test;
import org.springframework.data.repository.query.parser.PartTree;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.persistence.entity.MorosoExtGuaraniEntity;

import static org.assertj.core.api.Assertions.assertThat;

class JpaMorosoExtGuaraniRepositoryTest {

    @Test
    void derivaConsultaPorMorosoOrdenadaPorTipoDeuda() {
        PartTree tree = new PartTree("findAllByIdMorosoExtOrderByTipoDeudaAsc", MorosoExtGuaraniEntity.class);

        assertThat(tree.getParts()).singleElement()
                .extracting(part -> part.getProperty().toDotPath())
                .isEqualTo("idMorosoExt");
        assertThat(tree.getSort()).isNotNull();
        assertThat(tree.getSort().getOrderFor("tipoDeuda")).isNotNull();
    }
}

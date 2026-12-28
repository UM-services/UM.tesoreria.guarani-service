package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.persistence.repository;

import org.junit.jupiter.api.Test;
import org.springframework.data.repository.query.parser.PartTree;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.persistence.entity.MorosoGuaraniEntity;

import static org.assertj.core.api.Assertions.assertThat;

class JpaMorosoGuaraniRepositoryTest {

    @Test
    void derivaConsultaPorAlumnoOrdenadaPorId() {
        PartTree tree = new PartTree("findAllByAlumnoOrderByIdMorosoAsc", MorosoGuaraniEntity.class);

        assertThat(tree.getParts()).singleElement()
                .extracting(part -> part.getProperty().toDotPath())
                .isEqualTo("alumno");
        assertThat(tree.getSort()).isNotNull();
        assertThat(tree.getSort().getOrderFor("idMoroso")).isNotNull();
    }
}

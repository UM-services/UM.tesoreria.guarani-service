package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@IdClass(MorosoExtGuaraniEntity.CompositeId.class)
@Table(name = "int_sq_morosos_ext", schema = "negocio_nsg")
public class MorosoExtGuaraniEntity {

    @Id
    @Column(name = "id_moroso_ext", nullable = false)
    private Integer idMorosoExt;

    @Id
    @Column(name = "tipo_deuda", nullable = false)
    private Short tipoDeuda;

    @Column(name = "deuda")
    private BigDecimal deuda;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class CompositeId implements Serializable {
        private Integer idMorosoExt;
        private Short tipoDeuda;
    }
}

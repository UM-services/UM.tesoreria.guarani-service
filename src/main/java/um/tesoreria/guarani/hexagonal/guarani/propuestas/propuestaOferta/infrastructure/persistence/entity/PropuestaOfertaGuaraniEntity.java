package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaOferta.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@IdClass(PropuestaOfertaGuaraniEntity.CompositeId.class)
@Table(name = "sga_propuestas_oferta", schema = "negocio")
public class PropuestaOfertaGuaraniEntity {

    @Id
    @Column(name = "propuesta", nullable = false)
    private Integer propuesta;

    @Id
    @Column(name = "ubicacion", nullable = false)
    private Integer ubicacion;

    @Column(name = "institucion_araucano")
    private Integer institucionAraucano;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class CompositeId implements Serializable {
        private Integer propuesta;
        private Integer ubicacion;
    }
}

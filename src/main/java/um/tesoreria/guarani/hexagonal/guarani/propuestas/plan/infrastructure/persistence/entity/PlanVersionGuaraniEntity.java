package um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sga_planes_versiones", schema = "negocio")
public class PlanVersionGuaraniEntity {

    @Id
    private Integer planVersion;

    private Integer plan;
    private String nombre;
    @Column(columnDefinition = "bpchar")
    private String estado;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "plan", referencedColumnName = "plan", insertable = false, updatable = false)
    private PlanGuaraniEntity planRel;
}

package um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sga_planes", schema = "negocio")
public class PlanGuaraniEntity {

    @Id
    private Integer plan;

    private Integer propuesta;
    private String nombre;
    private String codigo;
    @Column(columnDefinition = "bpchar")
    private String estado;
}

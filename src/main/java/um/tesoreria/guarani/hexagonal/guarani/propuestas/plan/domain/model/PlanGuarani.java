package um.tesoreria.guarani.hexagonal.guarani.propuestas.plan.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlanGuarani {
    private Integer plan;
    private Integer planVersion;
    private Integer propuesta;
    private String planNombre;
    private String versionNombre;
    private String estado;
}

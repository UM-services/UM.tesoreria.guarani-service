package um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlanEstudio {
    private Integer plan;
    private Integer planVersion;
    private Integer propuesta;
    private String planNombre;
    private String versionNombre;
}

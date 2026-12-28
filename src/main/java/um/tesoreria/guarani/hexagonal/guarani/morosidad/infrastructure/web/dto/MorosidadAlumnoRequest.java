package um.tesoreria.guarani.hexagonal.guarani.morosidad.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MorosidadAlumnoRequest {

    @NotNull
    private Boolean moroso;

    private Integer nroTransaccion;

    private BigDecimal deuda;
}

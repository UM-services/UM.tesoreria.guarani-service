package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MorosoExtGuaraniCreateRequest {

    @NotNull
    private Integer idMorosoExt;

    @NotNull
    private Short tipoDeuda;

    private BigDecimal deuda;
}

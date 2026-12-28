package um.tesoreria.guarani.hexagonal.guarani.morosidad.infrastructure.web.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MorosidadDeudaResponse {

    private Short tipoDeuda;
    private BigDecimal deuda;
}

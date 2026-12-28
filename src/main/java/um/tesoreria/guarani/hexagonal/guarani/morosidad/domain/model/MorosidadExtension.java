package um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.model;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MorosidadExtension {
    private Short tipoDeuda;
    private BigDecimal deuda;
}

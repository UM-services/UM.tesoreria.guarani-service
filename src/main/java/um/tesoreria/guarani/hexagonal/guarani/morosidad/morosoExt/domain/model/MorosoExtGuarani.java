package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.model;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MorosoExtGuarani {

    private Integer idMorosoExt;
    private Short tipoDeuda;
    private BigDecimal deuda;
}

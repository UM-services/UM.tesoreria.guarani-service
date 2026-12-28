package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.web.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MorosoExtGuaraniResponse {

    private Integer idMorosoExt;
    private Short tipoDeuda;
    private BigDecimal deuda;
}

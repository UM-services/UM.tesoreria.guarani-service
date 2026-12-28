package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MorosoGuaraniRequest {

    @NotNull
    private Integer alumno;

    @NotNull
    private Integer nroTransaccion;

    private LocalDate fecha;
}

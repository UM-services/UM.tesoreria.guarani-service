package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.web.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MorosoGuaraniResponse {

    private Integer idMoroso;
    private Integer alumno;
    private Integer nroTransaccion;
    private LocalDate fecha;
}

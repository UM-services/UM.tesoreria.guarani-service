package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.model;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MorosoGuarani {

    private Integer idMoroso;
    private Integer alumno;
    private Integer nroTransaccion;
    private LocalDate fecha;
}

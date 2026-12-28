package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaOferta.infrastructure.web.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropuestaOfertaGuaraniResponse {
    private Integer propuesta;
    private Integer ubicacion;
    private Integer institucionAraucano;
    private PropuestaResumenResponse propuestaRel;
}

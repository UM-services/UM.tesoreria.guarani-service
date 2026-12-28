package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaOferta.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropuestaOfertaGuarani {
    private Integer propuesta;
    private Integer ubicacion;
    private Integer institucionAraucano;
    private PropuestaResumen propuestaRel;
}

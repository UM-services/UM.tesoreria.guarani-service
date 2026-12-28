package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropuestaAspiraResumen {
    private Integer propuesta;
    private LocalDate fechaInscripcion;
}

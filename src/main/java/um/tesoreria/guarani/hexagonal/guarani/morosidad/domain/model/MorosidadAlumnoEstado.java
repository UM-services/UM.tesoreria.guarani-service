package um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.model;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MorosidadAlumnoEstado {

    private Integer alumno;
    private Boolean moroso;
    private Integer idMoroso;
    private LocalDate fecha;
    private List<MorosidadDeuda> tiposDeuda;
}

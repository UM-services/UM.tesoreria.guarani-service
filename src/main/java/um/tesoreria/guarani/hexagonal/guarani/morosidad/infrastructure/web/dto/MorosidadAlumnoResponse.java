package um.tesoreria.guarani.hexagonal.guarani.morosidad.infrastructure.web.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MorosidadAlumnoResponse {

    private Integer alumno;
    private Boolean moroso;
    private Integer idMoroso;
    private LocalDate fecha;
    private List<MorosidadDeudaResponse> tiposDeuda;
}

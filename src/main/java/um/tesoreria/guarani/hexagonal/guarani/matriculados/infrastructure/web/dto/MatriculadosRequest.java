package um.tesoreria.guarani.hexagonal.guarani.matriculados.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatriculadosRequest {

    @NotNull
    private Integer responsableAcademicaId;

    @NotNull
    private Integer ubicacionId;

    @NotNull
    private Integer anioAcademico;

    private Integer propuestaTipo;

    private Integer propuesta;

    private Boolean incluirPasivos;
}

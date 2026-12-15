package um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArancelInputRequest {

    @NotBlank
    private String documento;

    @NotNull
    private Integer anioAcademico;

    private Integer responsableAcademicaId;
    private Integer ubicacionId;
    private Integer planVersion;
}

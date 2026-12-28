package um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArancelInputConsulta {
    private String documento;
    private Integer anioAcademico;
    private Integer responsableAcademicaId;
    private Integer ubicacionId;
    private Integer planVersion;
}

package um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArancelCursada {
    private Integer alumno;
    private Integer responsableAcademica;
    private Integer planVersion;
    private String actividadCodigo;
    private String actividadNombre;
    private Integer anioPlan;
    private String periodo;
}

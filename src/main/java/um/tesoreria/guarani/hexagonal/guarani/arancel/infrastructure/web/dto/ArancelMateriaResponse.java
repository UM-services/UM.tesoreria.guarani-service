package um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.web.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArancelMateriaResponse {
    private String materiaId;
    private String nombre;
    private Integer anioPlan;
    private String periodo;
}

package um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArancelMateriaResultado {
    private String materiaId;
    private String nombre;
    private Integer anioPlan;
    private String periodo;
}

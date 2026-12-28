package um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArancelPlanMateria {
    private Integer materiaId;
    private Integer anioPlan;
    private String periodo;
}

package um.tesoreria.guarani.hexagonal.guarani.cursadas.cursada.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Materia del plan de estudios, con el año de carrera y el período en que se dicta.
 * Es el denominador del cálculo de arancel: no depende de las materias que cursa el alumno.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlanMateriaGuarani {
    private Integer materiaId;
    private Integer anioPlan;
    private PeriodoCursada periodo;
}

package um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model;

import java.util.List;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArancelInputResultado {
    private Integer alumno;
    private Integer persona;
    private String documento;
    private Integer planVersion;
    private Integer anioAcademico;
    private List<ArancelMateriaResultado> materias;
    private List<ArancelMateriaResultado> planMaterias;
    private List<String> advertencias;
}

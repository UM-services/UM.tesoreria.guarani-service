package um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.web.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArancelInputResponse {
    private Integer alumno;
    private Integer persona;
    private String documento;
    private Integer planVersion;
    private Integer anioAcademico;
    private List<ArancelMateriaResponse> materias;
    private List<ArancelMateriaResponse> planMaterias;
    private List<String> advertencias;
}

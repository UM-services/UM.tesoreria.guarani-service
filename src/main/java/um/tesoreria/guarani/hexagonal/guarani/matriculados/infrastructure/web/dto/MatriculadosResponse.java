package um.tesoreria.guarani.hexagonal.guarani.matriculados.infrastructure.web.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatriculadosResponse {
    private Integer responsableAcademicaId;
    private String responsableAcademicaNombre;
    private Integer ubicacionId;
    private String ubicacionNombre;
    private Integer anioAcademico;
    private Integer total;
    private Integer conMaterias;
    private Integer sinMaterias;
    private List<MatriculadoResponse> alumnos;
}

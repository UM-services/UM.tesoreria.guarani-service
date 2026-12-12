package um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatriculadosResultado {
    private Integer responsableAcademicaId;
    private String responsableAcademicaNombre;
    private Integer ubicacionId;
    private String ubicacionNombre;
    private Integer anioAcademico;
    private List<Matriculado> alumnos;
}

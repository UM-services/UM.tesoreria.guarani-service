package um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatriculadosFiltro {
    private Integer responsableAcademicaId;
    private Integer ubicacionId;
    private Integer anioAcademico;
    private Integer propuestaTipo;
    private Integer propuesta;
    private Boolean incluirPasivos;
}

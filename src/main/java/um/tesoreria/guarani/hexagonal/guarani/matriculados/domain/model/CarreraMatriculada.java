package um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarreraMatriculada {
    private Integer propuesta;
    private String nombre;
    private Integer propuestaTipo;
    private String propuestaTipoNombre;
}

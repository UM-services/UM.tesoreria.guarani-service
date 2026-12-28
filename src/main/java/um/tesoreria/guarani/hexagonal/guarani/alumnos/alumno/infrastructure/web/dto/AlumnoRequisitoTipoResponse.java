package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.web.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlumnoRequisitoTipoResponse {
    private Integer requisitoTipo;
    private String nombre;
    private String descripcion;
    private Integer regla;
    private String publico;
    private String icono;
}

package um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonaRequisitoTipoResumen {
    private Integer requisitoTipo;
    private String nombre;
    private String descripcion;
    private Integer regla;
    private String publico;
    private String icono;
}

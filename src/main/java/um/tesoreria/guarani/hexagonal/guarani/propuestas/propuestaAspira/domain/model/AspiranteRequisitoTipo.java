package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AspiranteRequisitoTipo {
    private Integer requisitoTipo;
    private String nombre;
    private String descripcion;
    private Integer regla;
    private String publico;
    private String icono;
}

package um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacion.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UbicacionTipoResumen {
    private Integer ubicacionTipo;
    private String nombre;
    private String descripcion;
}

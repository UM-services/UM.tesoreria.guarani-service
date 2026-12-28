package um.tesoreria.guarani.hexagonal.guarani.academicas.ubicacion.infrastructure.web.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UbicacionTipoResumenResponse {
    private Integer ubicacionTipo;
    private String nombre;
    private String descripcion;
}

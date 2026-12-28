package um.tesoreria.guarani.hexagonal.guarani.requisitos.requisito.infrastructure.web.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequisitoTipoResumenResponse {
    private Integer requisitoTipo;
    private String nombre;
    private String descripcion;
    private Integer regla;
    @Builder.Default
    private String publico = "N";
    private String icono;
}

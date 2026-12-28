package um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.infrastructure.web.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequisitoPresentadoTipoResponse {
    private Integer requisitoTipo;
    private String nombre;
    private String descripcion;
    private Integer regla;
    @Builder.Default
    private String publico = "N";
    private String icono;
}

package um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequisitoPresentadoTipoResumen {
    private Integer requisitoTipo;
    private String nombre;
    private String descripcion;
    private Integer regla;
    @Builder.Default
    private String publico = "N";
    private String icono;
}

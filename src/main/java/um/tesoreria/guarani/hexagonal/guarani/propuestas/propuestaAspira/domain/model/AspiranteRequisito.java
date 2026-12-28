package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AspiranteRequisito {
    private Integer requisito;
    private String nombre;
    private Integer requisitoTipo;
    private AspiranteRequisitoTipo requisitoTipoRel;
    private Integer requisitoSubordinadoDe;
    private String descripcion;
    private Integer regla;
    private Integer cacheable;
    private String requisitoIngreso;
    private String activo;
    private String tipoDocumentoDigital;
    private String requisitoEgreso;
    private String aplicaABecas;
}

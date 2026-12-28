package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlumnoPersonaRequisito {
    private Integer requisito;
    private String nombre;
    private Integer requisitoTipo;
    private AlumnoPersonaRequisitoTipo requisitoTipoRel;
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

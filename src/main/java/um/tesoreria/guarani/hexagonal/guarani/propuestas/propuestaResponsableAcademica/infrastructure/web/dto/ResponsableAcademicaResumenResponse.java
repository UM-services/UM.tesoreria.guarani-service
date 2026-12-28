package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.infrastructure.web.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponsableAcademicaResumenResponse {
    private Integer responsableAcademica;
    private String nombre;
    private String codigo;
    private Integer responsableAcademicaTipo;
    private Integer institucion;
    private Integer institucionAraucano;
    private String calle;
    private String numero;
    private Integer localidad;
    private String codigoPostal;
    private String telefono;
    private String fax;
    private String email;
    private Integer entidad;
}

package um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlumnoMatriculado {
    private Integer alumno;
    private Integer persona;
    private Integer propuesta;
    private Integer planVersion;
    private Integer ubicacion;
    private String calidad;
    private String apellido;
    private String nombres;
    private String documento;
    private String tipoDocumento;
}

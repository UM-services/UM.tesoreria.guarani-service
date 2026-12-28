package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlumnoPropuestaResponsableAcademica {
    private Integer propuesta;
    private Integer responsableAcademica;
    private AlumnoPropuesta propuestaRel;
    private AlumnoPropuestaResponsable responsableAcademicaRel;
    private String informaAraucanoCodigoUa;
}

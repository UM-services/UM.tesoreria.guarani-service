package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropuestaResponsableAcademicaResumen {
    private Integer propuesta;
    private Integer responsableAcademica;
    private ResponsableAcademicaResumen responsableAcademicaRel;
    private String informaAraucanoCodigoUa;
}

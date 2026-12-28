package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropuestaResponsableResumen {
    private Integer propuesta;
    private Integer responsableAcademica;
    private ResponsableAcademicaResumen responsableAcademicaRel;
    private String informaAraucanoCodigoUa;
}

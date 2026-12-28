package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropuestaResponsableAcademicaGuarani {
    private Integer propuesta;
    private PropuestaResumen propuestaRel;
    private Integer responsableAcademica;
    private ResponsableAcademicaResumen responsableAcademicaRel;
    private String informaAraucanoCodigoUa;
}

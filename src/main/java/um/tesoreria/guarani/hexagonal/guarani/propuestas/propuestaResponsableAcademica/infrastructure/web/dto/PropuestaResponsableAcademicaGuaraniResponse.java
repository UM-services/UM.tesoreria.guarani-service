package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.infrastructure.web.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropuestaResponsableAcademicaGuaraniResponse {
    private Integer propuesta;
    private Integer responsableAcademica;
    private PropuestaResumenResponse propuestaRel;
    private ResponsableAcademicaResumenResponse responsableAcademicaRel;
    private String informaAraucanoCodigoUa;
}

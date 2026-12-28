package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.infrastructure.web.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropuestaResponsableAcademicaResumenResponse {
    private Integer propuesta;
    private Integer responsableAcademica;
    private PropuestaGuaraniResponse propuestaRel;
    private ResponsableAcademicaResumenResponse responsableAcademicaRel;
    private String informaAraucanoCodigoUa;
}

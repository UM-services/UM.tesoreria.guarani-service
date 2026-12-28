package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.infrastructure.web.dto;

import java.time.LocalDate;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AspiranteDocumentoResponse {
    private Integer documento;
    private Integer persona;
    private Short paisDocumento;
    private Short tipoDocumento;
    private AspiranteTipoDocumentoResponse tipoDocumentoRel;
    private String nroDocumento;
    private LocalDate fechaOtorgamiento;
    private LocalDate fechaVencimiento;
    private String validadoConRenaper;
}

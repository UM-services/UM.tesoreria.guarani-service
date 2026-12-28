package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model;

import java.time.LocalDate;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AspiranteDocumento {
    private Integer documento;
    private Integer persona;
    private Short paisDocumento;
    private Short tipoDocumento;
    private AspiranteTipoDocumento tipoDocumentoRel;
    private String nroDocumento;
    private LocalDate fechaOtorgamiento;
    private LocalDate fechaVencimiento;
    private String validadoConRenaper;
}

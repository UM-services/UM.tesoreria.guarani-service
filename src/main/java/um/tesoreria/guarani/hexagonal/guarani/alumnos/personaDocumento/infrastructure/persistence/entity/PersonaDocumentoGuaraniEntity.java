package um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "mdp_personas_documentos", schema = "negocio")
public class PersonaDocumentoGuaraniEntity {

    @Id
    private Integer documento;

    private Integer persona;
    private Short paisDocumento;
    private Short tipoDocumento;
    private String nroDocumento;
    private LocalDate fechaOtorgamiento;
    private LocalDate fechaVencimiento;

    @Column(columnDefinition = "bpchar")
    private String validadoConRenaper;

}

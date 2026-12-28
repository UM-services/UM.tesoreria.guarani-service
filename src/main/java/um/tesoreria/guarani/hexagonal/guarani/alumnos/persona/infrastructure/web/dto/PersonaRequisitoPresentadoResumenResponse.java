package um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.infrastructure.web.dto;

import java.time.LocalDate;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonaRequisitoPresentadoResumenResponse {
    private Integer requisitoPresentado;
    private Integer persona;
    private Integer requisito;
    private LocalDate fechaPresentacion;
    private LocalDate fechaVencimiento;
    private LocalDate fechaAlta;
    private Integer requisitoDigital;
    private String observaciones;
    private PersonaRequisitoResumenResponse requisitoRel;
}

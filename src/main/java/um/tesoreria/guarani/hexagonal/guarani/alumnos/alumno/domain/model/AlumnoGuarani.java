package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model;

import java.math.BigDecimal;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlumnoGuarani {
    private Integer alumno;
    private String legajo;
    private Integer persona;
    private AlumnoPersona personaRel;
    private Integer propuesta;
    private Integer planVersion;
    private Integer ubicacion;
    private String modalidad;
    private Integer division;
    private Short anioCursada;
    private Short cantidadReadmisiones;
    private String regular;
    private String calidad;
    private BigDecimal coeficiente;
}

package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model;

import java.math.BigDecimal;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonaCore {
    private Long uniqueId;
    private BigDecimal personaId;
    private Integer documentoId;
    private String apellido;
    private String nombre;
    private String sexo;
    private Byte primero;
    private String cuit;
    private String cbu;
    private String password;
    private Byte hpum;
    private String numeroPrefijo;
    private String numeroPosfijo;
    private Long guaraniPersona;
}

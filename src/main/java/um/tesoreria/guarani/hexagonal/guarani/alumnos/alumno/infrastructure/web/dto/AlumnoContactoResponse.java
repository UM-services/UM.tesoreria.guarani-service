package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.web.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlumnoContactoResponse {
    private Integer personaContacto;
    private Integer persona;
    private String contactoTipo;
    private String otrosContactos;
    private String email;
    private String telefonoCodigoArea;
    private String telefonoNumero;
}

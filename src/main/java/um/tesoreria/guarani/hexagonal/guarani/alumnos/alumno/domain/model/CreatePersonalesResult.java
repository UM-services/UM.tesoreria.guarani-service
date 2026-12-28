package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePersonalesResult {

    private Boolean result;
    private AlumnoGuarani alumnoGuarani;
    private AlumnoPropuesta propuestaGuarani;
    private PersonaCore persona;
    private DomicilioCore domicilio;

    public boolean esCreado() {
        return Boolean.TRUE.equals(result) && persona != null;
    }
}

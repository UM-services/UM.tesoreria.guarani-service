package um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArancelAlumno {
    private Integer alumno;
    private Integer persona;
    private Integer planVersion;
    private Integer ubicacion;
}

package um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AspiranteMatriculado {
    private Integer persona;
    private Integer propuesta;
    private Integer situacionAsp;
    private LocalDate fechaInscripcion;
}

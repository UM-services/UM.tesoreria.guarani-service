package um.tesoreria.guarani.hexagonal.guarani.matriculados.infrastructure.web.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LectivoResponse {
    private Integer anioAcademico;
    private String nombre;
}

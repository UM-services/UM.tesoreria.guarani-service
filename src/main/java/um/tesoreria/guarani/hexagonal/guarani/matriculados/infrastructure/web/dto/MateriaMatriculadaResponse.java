package um.tesoreria.guarani.hexagonal.guarani.matriculados.infrastructure.web.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MateriaMatriculadaResponse {
    private String materia;
    private String codigo;
    private String comision;
    private String periodo;
    private String periodoNombre;
    private Integer periodoLectivo;
    private String periodoLectivoNombre;
    private Integer anioPlan;
    private Short anioCursada;
    private String estado;
    private LocalDate fechaInscripcion;
}

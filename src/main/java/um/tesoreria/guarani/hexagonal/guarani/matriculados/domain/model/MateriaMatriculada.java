package um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MateriaMatriculada {
    private Integer alumno;
    private String materia;
    private String codigo;
    private String comision;
    private PeriodoMateria periodo;
    private String periodoNombre;
    private Integer periodoLectivo;
    private String periodoLectivoNombre;
    private Integer anioPlan;
    private Short anioCursada;
    private String estado;
    private LocalDate fechaInscripcion;
}

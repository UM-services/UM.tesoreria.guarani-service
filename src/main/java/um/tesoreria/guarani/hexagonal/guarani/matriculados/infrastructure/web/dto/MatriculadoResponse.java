package um.tesoreria.guarani.hexagonal.guarani.matriculados.infrastructure.web.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatriculadoResponse {
    private Integer persona;
    private String documento;
    private String tipoDocumento;
    private String apellido;
    private String nombres;
    private Integer alumno;
    private Integer propuesta;
    private String propuestaNombre;
    private Integer propuestaTipo;
    private String propuestaTipoNombre;
    private Integer plan;
    private Integer planVersion;
    private String planNombre;
    private String planVersionNombre;
    private Integer ubicacion;
    private String sede;
    private String calidad;
    private Integer situacionAsp;
    private String estado;
    private LocalDate fechaInscripcion;
    private Integer cantidadMaterias;
    private List<MateriaMatriculadaResponse> materias;
}

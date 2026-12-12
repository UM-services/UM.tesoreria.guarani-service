package um.tesoreria.guarani.hexagonal.guarani.matriculados.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.*;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.infrastructure.web.dto.*;

import java.util.List;

@Component
public class MatriculadosDtoMapper {

    public MatriculadosFiltro toDomain(MatriculadosRequest request) {
        if (request == null) {
            return null;
        }
        return MatriculadosFiltro.builder()
                .responsableAcademicaId(request.getResponsableAcademicaId())
                .ubicacionId(request.getUbicacionId())
                .anioAcademico(request.getAnioAcademico())
                .propuestaTipo(request.getPropuestaTipo())
                .propuesta(request.getPropuesta())
                .incluirPasivos(Boolean.TRUE.equals(request.getIncluirPasivos()))
                .build();
    }

    public MatriculadosResponse toResponse(MatriculadosResultado resultado) {
        if (resultado == null) {
            return null;
        }
        List<MatriculadoResponse> alumnos = resultado.getAlumnos() == null
                ? List.of()
                : resultado.getAlumnos().stream().map(this::toResponse).toList();
        int conMaterias = (int) alumnos.stream()
                .filter(alumno -> alumno.getCantidadMaterias() != null && alumno.getCantidadMaterias() > 0)
                .count();
        return MatriculadosResponse.builder()
                .responsableAcademicaId(resultado.getResponsableAcademicaId())
                .responsableAcademicaNombre(resultado.getResponsableAcademicaNombre())
                .ubicacionId(resultado.getUbicacionId())
                .ubicacionNombre(resultado.getUbicacionNombre())
                .anioAcademico(resultado.getAnioAcademico())
                .total(alumnos.size())
                .conMaterias(conMaterias)
                .sinMaterias(alumnos.size() - conMaterias)
                .alumnos(alumnos)
                .build();
    }

    public MatriculadoResponse toResponse(Matriculado matriculado) {
        if (matriculado == null) {
            return null;
        }
        return MatriculadoResponse.builder()
                .persona(matriculado.getPersona())
                .documento(matriculado.getDocumento())
                .tipoDocumento(matriculado.getTipoDocumento())
                .apellido(matriculado.getApellido())
                .nombres(matriculado.getNombres())
                .alumno(matriculado.getAlumno())
                .propuesta(matriculado.getPropuesta())
                .propuestaNombre(matriculado.getPropuestaNombre())
                .propuestaTipo(matriculado.getPropuestaTipo())
                .propuestaTipoNombre(matriculado.getPropuestaTipoNombre())
                .plan(matriculado.getPlan())
                .planVersion(matriculado.getPlanVersion())
                .planNombre(matriculado.getPlanNombre())
                .planVersionNombre(matriculado.getPlanVersionNombre())
                .ubicacion(matriculado.getUbicacion())
                .sede(matriculado.getSede())
                .calidad(matriculado.getCalidad())
                .situacionAsp(matriculado.getSituacionAsp())
                .estado(matriculado.getEstado() == null ? null : matriculado.getEstado().name())
                .fechaInscripcion(matriculado.getFechaInscripcion())
                .cantidadMaterias(matriculado.getCantidadMaterias())
                .materias(matriculado.getMaterias() == null
                        ? List.of()
                        : matriculado.getMaterias().stream().map(this::toResponse).toList())
                .build();
    }

    public MateriaMatriculadaResponse toResponse(MateriaMatriculada materia) {
        if (materia == null) {
            return null;
        }
        return MateriaMatriculadaResponse.builder()
                .materia(materia.getMateria())
                .codigo(materia.getCodigo())
                .comision(materia.getComision())
                .periodo(materia.getPeriodo() == null ? null : materia.getPeriodo().name())
                .periodoNombre(materia.getPeriodoNombre())
                .periodoLectivo(materia.getPeriodoLectivo())
                .periodoLectivoNombre(materia.getPeriodoLectivoNombre())
                .anioPlan(materia.getAnioPlan())
                .anioCursada(materia.getAnioCursada())
                .estado(materia.getEstado())
                .fechaInscripcion(materia.getFechaInscripcion())
                .build();
    }

    public LectivoResponse toLectivoResponse(Integer anioAcademico) {
        if (anioAcademico == null) {
            return null;
        }
        return LectivoResponse.builder()
                .anioAcademico(anioAcademico)
                .nombre(String.valueOf(anioAcademico))
                .build();
    }
}

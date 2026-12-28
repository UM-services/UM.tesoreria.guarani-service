package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.client.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPropuesta;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPropuestaResponsable;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPropuestaResponsableAcademica;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPropuestaTipo;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.out.AlumnoPropuestaGateway;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.ports.in.FindPropuestaGuaraniUseCase;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AlumnoPropuestaAdapter implements AlumnoPropuestaGateway {

    private final FindPropuestaGuaraniUseCase findPropuestaGuaraniUseCase;

    @Override
    public Optional<AlumnoPropuesta> findByPropuestaId(Integer propuestaId) {
        if (propuestaId == null) {
            return Optional.empty();
        }
        return findPropuestaGuaraniUseCase.findByPropuestaId(propuestaId).map(propuesta -> {
            var tipoValue = propuesta.getPropuestaTipoRel();
            AlumnoPropuestaTipo tipo = tipoValue == null ? null : AlumnoPropuestaTipo.builder()
                    .propuestaTipo(tipoValue.getPropuestaTipo())
                    .descripcion(tipoValue.getDescripcion())
                    .otorgaTitulo(tipoValue.getOtorgaTitulo())
                    .reportaAraucano(tipoValue.getReportaAraucano())
                    .permiteMatricular(tipoValue.getPermiteMatricular())
                    .permiteInscribir(tipoValue.getPermiteInscribir())
                    .controlRegularidad(tipoValue.getControlRegularidad())
                    .disponibleEnAutogestion(tipoValue.getDisponibleEnAutogestion())
                    .informarMovilidadInternacional(tipoValue.getInformarMovilidadInternacional())
                    .build();
            List<AlumnoPropuestaResponsableAcademica> responsables = new ArrayList<>();
            if (propuesta.getResponsablesAcademicas() != null) {
                for (var row : propuesta.getResponsablesAcademicas()) {
                    var responsableValue = row.getResponsableAcademicaRel();
                    AlumnoPropuestaResponsable responsable = responsableValue == null ? null
                            : AlumnoPropuestaResponsable.builder()
                            .responsableAcademica(responsableValue.getResponsableAcademica())
                            .nombre(responsableValue.getNombre())
                            .codigo(responsableValue.getCodigo())
                            .responsableAcademicaTipo(responsableValue.getResponsableAcademicaTipo())
                            .institucion(responsableValue.getInstitucion())
                            .institucionAraucano(responsableValue.getInstitucionAraucano())
                            .calle(responsableValue.getCalle())
                            .numero(responsableValue.getNumero())
                            .localidad(responsableValue.getLocalidad())
                            .codigoPostal(responsableValue.getCodigoPostal())
                            .telefono(responsableValue.getTelefono())
                            .fax(responsableValue.getFax())
                            .email(responsableValue.getEmail())
                            .entidad(responsableValue.getEntidad())
                            .build();
                    responsables.add(AlumnoPropuestaResponsableAcademica.builder()
                            .propuesta(row.getPropuesta())
                            .responsableAcademica(row.getResponsableAcademica())
                            .propuestaRel(null)
                            .responsableAcademicaRel(responsable)
                            .informaAraucanoCodigoUa(row.getInformaAraucanoCodigoUa())
                            .build());
                }
            }
            return AlumnoPropuesta.builder()
                    .propuesta(propuesta.getPropuesta())
                    .nombre(propuesta.getNombre())
                    .nombreAbreviado(propuesta.getNombreAbreviado())
                    .codigo(propuesta.getCodigo())
                    .propuestaTipo(propuesta.getPropuestaTipo())
                    .propuestaTipoRel(tipo)
                    .responsablesAcademicas(responsables)
                    .publica(propuesta.getPublica())
                    .documentoAlta(propuesta.getDocumentoAlta())
                    .fechaAlta(propuesta.getFechaAlta())
                    .campoDisciplinar(propuesta.getCampoDisciplinar())
                    .escalaCumplimiento(propuesta.getEscalaCumplimiento())
                    .documentoBaja(propuesta.getDocumentoBaja())
                    .fechaBaja(propuesta.getFechaBaja())
                    .aTermino(propuesta.getATermino())
                    .entidad(propuesta.getEntidad())
                    .estado(propuesta.getEstado())
                    .build();
        });
    }
}

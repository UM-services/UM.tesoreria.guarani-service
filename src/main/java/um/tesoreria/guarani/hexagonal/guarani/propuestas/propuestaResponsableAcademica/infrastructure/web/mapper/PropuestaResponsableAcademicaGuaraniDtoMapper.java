package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model.PropuestaResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model.PropuestaResponsableAcademicaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model.PropuestaResponsableResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model.PropuestaTipoResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model.ResponsableAcademicaResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.infrastructure.web.dto.PropuestaResumenResponse;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.infrastructure.web.dto.PropuestaResponsableAcademicaGuaraniResponse;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.infrastructure.web.dto.PropuestaTipoResumenResponse;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.infrastructure.web.dto.ResponsableAcademicaResumenResponse;

@Component
public class PropuestaResponsableAcademicaGuaraniDtoMapper {

    public PropuestaResponsableAcademicaGuaraniResponse toResponse(PropuestaResponsableAcademicaGuarani domain) {
        if (domain == null) {
            return null;
        }
        return PropuestaResponsableAcademicaGuaraniResponse.builder()
                .propuesta(domain.getPropuesta())
                .propuestaRel(toResponse(domain.getPropuestaRel()))
                .responsableAcademica(domain.getResponsableAcademica())
                .responsableAcademicaRel(toResponse(domain.getResponsableAcademicaRel()))
                .informaAraucanoCodigoUa(domain.getInformaAraucanoCodigoUa())
                .build();
    }

    public PropuestaResponsableAcademicaGuaraniResponse toResponseWithoutPropuesta(
            PropuestaResponsableAcademicaGuarani domain) {
        if (domain == null) {
            return null;
        }
        return PropuestaResponsableAcademicaGuaraniResponse.builder()
                .propuesta(domain.getPropuesta())
                .responsableAcademica(domain.getResponsableAcademica())
                .responsableAcademicaRel(toResponse(domain.getResponsableAcademicaRel()))
                .informaAraucanoCodigoUa(domain.getInformaAraucanoCodigoUa())
                .build();
    }

    private PropuestaResumenResponse toResponse(PropuestaResumen domain) {
        if (domain == null) {
            return null;
        }
        return PropuestaResumenResponse.builder()
                .propuesta(domain.getPropuesta())
                .nombre(domain.getNombre())
                .nombreAbreviado(domain.getNombreAbreviado())
                .codigo(domain.getCodigo())
                .propuestaTipo(domain.getPropuestaTipo())
                .propuestaTipoRel(toResponse(domain.getPropuestaTipoRel()))
                .responsablesAcademicas(domain.getResponsablesAcademicas() == null
                        ? java.util.List.of()
                        : domain.getResponsablesAcademicas().stream().map(this::toResponse).toList())
                .publica(domain.getPublica())
                .documentoAlta(domain.getDocumentoAlta())
                .fechaAlta(domain.getFechaAlta())
                .campoDisciplinar(domain.getCampoDisciplinar())
                .escalaCumplimiento(domain.getEscalaCumplimiento())
                .documentoBaja(domain.getDocumentoBaja())
                .fechaBaja(domain.getFechaBaja())
                .aTermino(domain.getATermino())
                .entidad(domain.getEntidad())
                .estado(domain.getEstado())
                .build();
    }

    private PropuestaResponsableAcademicaGuaraniResponse toResponse(PropuestaResponsableResumen domain) {
        if (domain == null) {
            return null;
        }
        return PropuestaResponsableAcademicaGuaraniResponse.builder()
                .propuesta(domain.getPropuesta())
                .responsableAcademica(domain.getResponsableAcademica())
                .responsableAcademicaRel(toResponse(domain.getResponsableAcademicaRel()))
                .informaAraucanoCodigoUa(domain.getInformaAraucanoCodigoUa())
                .build();
    }

    private PropuestaTipoResumenResponse toResponse(PropuestaTipoResumen domain) {
        if (domain == null) {
            return null;
        }
        return PropuestaTipoResumenResponse.builder()
                .propuestaTipo(domain.getPropuestaTipo())
                .descripcion(domain.getDescripcion())
                .otorgaTitulo(domain.getOtorgaTitulo())
                .reportaAraucano(domain.getReportaAraucano())
                .permiteMatricular(domain.getPermiteMatricular())
                .permiteInscribir(domain.getPermiteInscribir())
                .controlRegularidad(domain.getControlRegularidad())
                .disponibleEnAutogestion(domain.getDisponibleEnAutogestion())
                .informarMovilidadInternacional(domain.getInformarMovilidadInternacional())
                .build();
    }

    private ResponsableAcademicaResumenResponse toResponse(ResponsableAcademicaResumen domain) {
        if (domain == null) {
            return null;
        }
        return ResponsableAcademicaResumenResponse.builder()
                .responsableAcademica(domain.getResponsableAcademica())
                .nombre(domain.getNombre())
                .codigo(domain.getCodigo())
                .responsableAcademicaTipo(domain.getResponsableAcademicaTipo())
                .institucion(domain.getInstitucion())
                .institucionAraucano(domain.getInstitucionAraucano())
                .calle(domain.getCalle())
                .numero(domain.getNumero())
                .localidad(domain.getLocalidad())
                .codigoPostal(domain.getCodigoPostal())
                .telefono(domain.getTelefono())
                .fax(domain.getFax())
                .email(domain.getEmail())
                .entidad(domain.getEntidad())
                .build();
    }
}

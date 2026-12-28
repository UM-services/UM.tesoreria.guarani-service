package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.AspiranteContacto;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.AspiranteDocumento;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.AspirantePersona;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.AspiranteRequisito;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.AspiranteRequisitoPresentado;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.AspiranteRequisitoTipo;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.AspiranteTipoDocumento;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.PropuestaAspiraGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.infrastructure.web.dto.AspiranteContactoResponse;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.infrastructure.web.dto.AspiranteDocumentoResponse;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.infrastructure.web.dto.AspirantePersonaResponse;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.infrastructure.web.dto.AspiranteRequisitoPresentadoResponse;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.infrastructure.web.dto.AspiranteRequisitoResponse;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.infrastructure.web.dto.AspiranteRequisitoTipoResponse;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.infrastructure.web.dto.AspiranteTipoDocumentoResponse;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.infrastructure.web.dto.PropuestaAspiraGuaraniResponse;

@Component
public class PropuestaAspiraGuaraniDtoMapper {

    public PropuestaAspiraGuaraniResponse toResponse(PropuestaAspiraGuarani domain) {
        if (domain == null) return null;
        return PropuestaAspiraGuaraniResponse.builder()
                .propuestaAspira(domain.getPropuestaAspira())
                .persona(domain.getPersona())
                .personaRel(toResponse(domain.getPersonaRel()))
                .periodoInsc(domain.getPeriodoInsc())
                .anioAcademico(domain.getAnioAcademico())
                .propuesta(domain.getPropuesta())
                .planVersion(domain.getPlanVersion())
                .modalidad(domain.getModalidad())
                .ubicacion(domain.getUbicacion())
                .fechaInscripcion(domain.getFechaInscripcion())
                .fechaAlta(domain.getFechaAlta())
                .fechaRechazo(domain.getFechaRechazo())
                .tipoIngreso(domain.getTipoIngreso())
                .convenio(domain.getConvenio())
                .inscFueraDeTermino(domain.getInscFueraDeTermino())
                .motivoInscripcion(domain.getMotivoInscripcion())
                .situacionAsp(domain.getSituacionAsp())
                .observaciones(domain.getObservaciones())
                .situacionAspAnterior(domain.getSituacionAspAnterior())
                .observacionesRechazo(domain.getObservacionesRechazo())
                .nroTransaccion(domain.getNroTransaccion())
                .documentoIngreso(domain.getDocumentoIngreso())
                .sqToken(domain.getSqToken())
                .sqSincronizado(domain.getSqSincronizado())
                .datoEstudioAnterior(domain.getDatoEstudioAnterior())
                .interfaz(domain.getInterfaz())
                .build();
    }

    private AspirantePersonaResponse toResponse(AspirantePersona domain) {
        if (domain == null) return null;
        return AspirantePersonaResponse.builder()
                .persona(domain.getPersona())
                .apellido(domain.getApellido())
                .nombres(domain.getNombres())
                .apellidoElegido(domain.getApellidoElegido())
                .nombresElegido(domain.getNombresElegido())
                .sexo(domain.getSexo())
                .identidadGenero(domain.getIdentidadGenero())
                .identidadGeneroOtro(domain.getIdentidadGeneroOtro())
                .fechaNacimiento(domain.getFechaNacimiento())
                .localidadNacimiento(domain.getLocalidadNacimiento())
                .nacionalidad(domain.getNacionalidad())
                .fechaIngresoPais(domain.getFechaIngresoPais())
                .paisOrigen(domain.getPaisOrigen())
                .documentoPrincipal(domain.getDocumentoPrincipal())
                .documentoPrincipalRel(toResponse(domain.getDocumentoPrincipalRel()))
                .contactos(domain.getContactos() == null ? null : domain.getContactos().stream().map(this::toResponse).toList())
                .requisitosPresentados(domain.getRequisitosPresentados() == null ? null : domain.getRequisitosPresentados().stream()
                        .map(this::toResponse)
                        .filter(r -> r.getRequisitoRel() != null && r.getRequisitoRel().getRequisitoTipo() != null && r.getRequisitoRel().getRequisitoTipo() == 4)
                        .toList())
                .usuario(domain.getUsuario())
                .clave(domain.getClave())
                .fechaVencimientoClave(domain.getFechaVencimientoClave())
                .autenticacion(domain.getAutenticacion())
                .bloqueado(domain.getBloqueado())
                .token(domain.getToken())
                .tokenAlta(domain.getTokenAlta())
                .emailTemporal(domain.getEmailTemporal())
                .emailValido(domain.getEmailValido())
                .idImagen(domain.getIdImagen())
                .tipoUsuarioInicial(domain.getTipoUsuarioInicial())
                .pertenecePuebloOriginario(domain.getPertenecePuebloOriginario())
                .puebloOriginario(domain.getPuebloOriginario())
                .puebloOriginarioOtro(domain.getPuebloOriginarioOtro())
                .araiIdentificadorSso(domain.getAraiIdentificadorSso())
                .araiUuid(domain.getAraiUuid())
                .build();
    }

    private AspiranteDocumentoResponse toResponse(AspiranteDocumento domain) {
        if (domain == null) return null;
        return AspiranteDocumentoResponse.builder()
                .documento(domain.getDocumento())
                .persona(domain.getPersona())
                .paisDocumento(domain.getPaisDocumento())
                .tipoDocumento(domain.getTipoDocumento())
                .tipoDocumentoRel(toResponse(domain.getTipoDocumentoRel()))
                .nroDocumento(domain.getNroDocumento())
                .fechaOtorgamiento(domain.getFechaOtorgamiento())
                .fechaVencimiento(domain.getFechaVencimiento())
                .validadoConRenaper(domain.getValidadoConRenaper())
                .build();
    }

    private AspiranteTipoDocumentoResponse toResponse(AspiranteTipoDocumento domain) {
        if (domain == null) return null;
        return AspiranteTipoDocumentoResponse.builder()
                .tipoDocumento(domain.getTipoDocumento())
                .descripcion(domain.getDescripcion())
                .descAbreviada(domain.getDescAbreviada())
                .ordenPrincipal(domain.getOrdenPrincipal())
                .habilitaInscripcion(domain.getHabilitaInscripcion())
                .tipoDeDato(domain.getTipoDeDato())
                .puedeEliminarse(domain.getPuedeEliminarse())
                .expRegularValidacion(domain.getExpRegularValidacion())
                .expRegularMensaje(domain.getExpRegularMensaje())
                .build();
    }

    private AspiranteContactoResponse toResponse(AspiranteContacto domain) {
        if (domain == null) return null;
        return AspiranteContactoResponse.builder()
                .personaContacto(domain.getPersonaContacto())
                .persona(domain.getPersona())
                .contactoTipo(domain.getContactoTipo())
                .otrosContactos(domain.getOtrosContactos())
                .email(domain.getEmail())
                .telefonoCodigoArea(domain.getTelefonoCodigoArea())
                .telefonoNumero(domain.getTelefonoNumero())
                .build();
    }

    private AspiranteRequisitoPresentadoResponse toResponse(AspiranteRequisitoPresentado domain) {
        if (domain == null) return null;
        return AspiranteRequisitoPresentadoResponse.builder()
                .requisitoPresentado(domain.getRequisitoPresentado())
                .persona(domain.getPersona())
                .requisito(domain.getRequisito())
                .fechaPresentacion(domain.getFechaPresentacion())
                .fechaVencimiento(domain.getFechaVencimiento())
                .fechaAlta(domain.getFechaAlta())
                .requisitoDigital(domain.getRequisitoDigital())
                .observaciones(domain.getObservaciones())
                .requisitoRel(toResponse(domain.getRequisitoRel()))
                .build();
    }

    private AspiranteRequisitoResponse toResponse(AspiranteRequisito domain) {
        if (domain == null) return null;
        return AspiranteRequisitoResponse.builder()
                .requisito(domain.getRequisito())
                .nombre(domain.getNombre())
                .requisitoTipo(domain.getRequisitoTipo())
                .requisitoTipoRel(toResponse(domain.getRequisitoTipoRel()))
                .requisitoSubordinadoDe(domain.getRequisitoSubordinadoDe())
                .descripcion(domain.getDescripcion())
                .regla(domain.getRegla())
                .cacheable(domain.getCacheable())
                .requisitoIngreso(domain.getRequisitoIngreso())
                .activo(domain.getActivo())
                .tipoDocumentoDigital(domain.getTipoDocumentoDigital())
                .requisitoEgreso(domain.getRequisitoEgreso())
                .aplicaABecas(domain.getAplicaABecas())
                .build();
    }

    private AspiranteRequisitoTipoResponse toResponse(AspiranteRequisitoTipo domain) {
        if (domain == null) return null;
        return AspiranteRequisitoTipoResponse.builder()
                .requisitoTipo(domain.getRequisitoTipo())
                .nombre(domain.getNombre())
                .descripcion(domain.getDescripcion())
                .regla(domain.getRegla())
                .publico(domain.getPublico())
                .icono(domain.getIcono())
                .build();
    }
}

package um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaContactoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaDocumentoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaRequisitoPresentadoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaRequisitoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaRequisitoTipoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaTipoDocumentoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.infrastructure.web.dto.PersonaContactoResumenResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.infrastructure.web.dto.PersonaDocumentoResumenResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.infrastructure.web.dto.PersonaGuaraniResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.infrastructure.web.dto.PersonaRequisitoPresentadoResumenResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.infrastructure.web.dto.PersonaRequisitoResumenResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.infrastructure.web.dto.PersonaRequisitoTipoResumenResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.infrastructure.web.dto.PersonaTipoDocumentoResumenResponse;

import java.util.stream.Collectors;

@Component
public class PersonaGuaraniDtoMapper {

    public PersonaGuaraniResponse toResponse(PersonaGuarani domain) {
        if (domain == null) return null;
        return PersonaGuaraniResponse.builder()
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
                .contactos(domain.getContactos() == null ? null : domain.getContactos().stream().map(this::toResponse).collect(Collectors.toList()))
                .requisitosPresentados(domain.getRequisitosPresentados() == null ? null : domain.getRequisitosPresentados().stream()
                        .map(this::toResponse)
                        .filter(r -> r.getRequisitoRel() != null && r.getRequisitoRel().getRequisitoTipo() != null && r.getRequisitoRel().getRequisitoTipo() == 4)
                        .collect(Collectors.toList()))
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

    private PersonaDocumentoResumenResponse toResponse(PersonaDocumentoResumen domain) {
        if (domain == null) return null;
        return PersonaDocumentoResumenResponse.builder()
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

    private PersonaTipoDocumentoResumenResponse toResponse(PersonaTipoDocumentoResumen domain) {
        if (domain == null) return null;
        return PersonaTipoDocumentoResumenResponse.builder()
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

    private PersonaContactoResumenResponse toResponse(PersonaContactoResumen domain) {
        if (domain == null) return null;
        return PersonaContactoResumenResponse.builder()
                .personaContacto(domain.getPersonaContacto())
                .persona(domain.getPersona())
                .contactoTipo(domain.getContactoTipo())
                .otrosContactos(domain.getOtrosContactos())
                .email(domain.getEmail())
                .telefonoCodigoArea(domain.getTelefonoCodigoArea())
                .telefonoNumero(domain.getTelefonoNumero())
                .build();
    }

    private PersonaRequisitoPresentadoResumenResponse toResponse(PersonaRequisitoPresentadoResumen domain) {
        if (domain == null) return null;
        return PersonaRequisitoPresentadoResumenResponse.builder()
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

    private PersonaRequisitoResumenResponse toResponse(PersonaRequisitoResumen domain) {
        if (domain == null) return null;
        return PersonaRequisitoResumenResponse.builder()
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

    private PersonaRequisitoTipoResumenResponse toResponse(PersonaRequisitoTipoResumen domain) {
        if (domain == null) return null;
        return PersonaRequisitoTipoResumenResponse.builder()
                .requisitoTipo(domain.getRequisitoTipo())
                .nombre(domain.getNombre())
                .descripcion(domain.getDescripcion())
                .regla(domain.getRegla())
                .publico(domain.getPublico())
                .icono(domain.getIcono())
                .build();
    }
}

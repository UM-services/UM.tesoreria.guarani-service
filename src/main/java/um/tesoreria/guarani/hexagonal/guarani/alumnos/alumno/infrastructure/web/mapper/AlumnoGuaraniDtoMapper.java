package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPersona;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPersonaContacto;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPersonaDocumento;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPersonaRequisito;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPersonaRequisitoPresentado;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPersonaRequisitoTipo;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPersonaTipoDocumento;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.web.dto.AlumnoContactoResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.web.dto.AlumnoDocumentoResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.web.dto.AlumnoGuaraniResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.web.dto.AlumnoRequisitoPresentadoResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.web.dto.AlumnoRequisitoResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.web.dto.AlumnoRequisitoTipoResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.web.dto.AlumnoTipoDocumentoResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.web.dto.PersonaAlumnoGuaraniResponse;

@Component
public class AlumnoGuaraniDtoMapper {

    public AlumnoGuaraniResponse toResponse(AlumnoGuarani domain) {
        if (domain == null) return null;
        return AlumnoGuaraniResponse.builder()
                .alumno(domain.getAlumno())
                .legajo(domain.getLegajo())
                .persona(domain.getPersona())
                .personaRel(toPersonaResponse(domain))
                .propuesta(domain.getPropuesta())
                .planVersion(domain.getPlanVersion())
                .ubicacion(domain.getUbicacion())
                .modalidad(domain.getModalidad())
                .division(domain.getDivision())
                .anioCursada(domain.getAnioCursada())
                .cantidadReadmisiones(domain.getCantidadReadmisiones())
                .regular(domain.getRegular())
                .calidad(domain.getCalidad())
                .coeficiente(domain.getCoeficiente())
                .build();
    }

    private PersonaAlumnoGuaraniResponse toPersonaResponse(AlumnoGuarani alumno) {
        var persona = alumno.getPersonaRel();
        if (persona == null) return null;

        return PersonaAlumnoGuaraniResponse.builder()
                .persona(persona.getPersona())
                .apellido(persona.getApellido())
                .nombres(persona.getNombres())
                .apellidoElegido(persona.getApellidoElegido())
                .nombresElegido(persona.getNombresElegido())
                .sexo(persona.getSexo())
                .identidadGenero(persona.getIdentidadGenero())
                .identidadGeneroOtro(persona.getIdentidadGeneroOtro())
                .fechaNacimiento(persona.getFechaNacimiento())
                .localidadNacimiento(persona.getLocalidadNacimiento())
                .nacionalidad(persona.getNacionalidad())
                .fechaIngresoPais(persona.getFechaIngresoPais())
                .paisOrigen(persona.getPaisOrigen())
                .documentoPrincipal(persona.getDocumentoPrincipal())
                .documentoPrincipalRel(toResponse(persona.getDocumentoPrincipalRel()))
                .contactos(persona.getContactos() == null ? null : persona.getContactos().stream().map(this::toResponse).toList())
                .requisitosPresentados(persona.getRequisitosPresentados() == null ? null : persona.getRequisitosPresentados().stream()
                        .map(this::toResponse)
                        .filter(requisito -> requisito.getRequisitoRel() != null
                                && requisito.getRequisitoRel().getRequisitoTipo() != null
                                && requisito.getRequisitoRel().getRequisitoTipo() == 4)
                        .toList())
                .emailTemporal(persona.getEmailTemporal())
                .emailValido(persona.getEmailValido())
                .idImagen(persona.getIdImagen())
                .tipoUsuarioInicial(persona.getTipoUsuarioInicial())
                .pertenecePuebloOriginario(persona.getPertenecePuebloOriginario())
                .puebloOriginario(persona.getPuebloOriginario())
                .puebloOriginarioOtro(persona.getPuebloOriginarioOtro())
                .araiIdentificadorSso(persona.getAraiIdentificadorSso())
                .build();
    }

    private AlumnoDocumentoResponse toResponse(AlumnoPersonaDocumento domain) {
        if (domain == null) return null;
        return AlumnoDocumentoResponse.builder()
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

    private AlumnoTipoDocumentoResponse toResponse(AlumnoPersonaTipoDocumento domain) {
        if (domain == null) return null;
        return AlumnoTipoDocumentoResponse.builder()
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

    private AlumnoContactoResponse toResponse(AlumnoPersonaContacto domain) {
        if (domain == null) return null;
        return AlumnoContactoResponse.builder()
                .personaContacto(domain.getPersonaContacto())
                .persona(domain.getPersona())
                .contactoTipo(domain.getContactoTipo())
                .otrosContactos(domain.getOtrosContactos())
                .email(domain.getEmail())
                .telefonoCodigoArea(domain.getTelefonoCodigoArea())
                .telefonoNumero(domain.getTelefonoNumero())
                .build();
    }

    private AlumnoRequisitoPresentadoResponse toResponse(AlumnoPersonaRequisitoPresentado domain) {
        if (domain == null) return null;
        return AlumnoRequisitoPresentadoResponse.builder()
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

    private AlumnoRequisitoResponse toResponse(AlumnoPersonaRequisito domain) {
        if (domain == null) return null;
        return AlumnoRequisitoResponse.builder()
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

    private AlumnoRequisitoTipoResponse toResponse(AlumnoPersonaRequisitoTipo domain) {
        if (domain == null) return null;
        return AlumnoRequisitoTipoResponse.builder()
                .requisitoTipo(domain.getRequisitoTipo())
                .nombre(domain.getNombre())
                .descripcion(domain.getDescripcion())
                .regla(domain.getRegla())
                .publico(domain.getPublico())
                .icono(domain.getIcono())
                .build();
    }
}

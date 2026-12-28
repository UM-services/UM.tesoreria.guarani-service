package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.client.adapter;

import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.CreatePersonalesResult;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.DomicilioCore;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.PersonaCore;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.client.dto.CreatePersonalesResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.client.dto.DomicilioCoreResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.client.dto.PersonaCoreResponse;

@Component
public class CreatePersonalesResponseMapper {

    public CreatePersonalesResult toDomain(CreatePersonalesResponse response) {
        if (response == null) {
            return null;
        }
        return CreatePersonalesResult.builder()
                .result(response.getResult())
                .alumnoGuarani(response.getAlumnoGuarani())
                .propuestaGuarani(response.getPropuestaGuarani())
                .persona(toDomain(response.getPersona()))
                .domicilio(toDomain(response.getDomicilio()))
                .build();
    }

    public CreatePersonalesResponse toResponse(CreatePersonalesResult result) {
        if (result == null) {
            return null;
        }
        return CreatePersonalesResponse.builder()
                .result(result.getResult())
                .alumnoGuarani(result.getAlumnoGuarani())
                .propuestaGuarani(result.getPropuestaGuarani())
                .persona(toResponse(result.getPersona()))
                .domicilio(toResponse(result.getDomicilio()))
                .build();
    }

    private PersonaCore toDomain(PersonaCoreResponse response) {
        if (response == null) {
            return null;
        }
        return PersonaCore.builder()
                .uniqueId(response.getUniqueId())
                .personaId(response.getPersonaId())
                .documentoId(response.getDocumentoId())
                .apellido(response.getApellido())
                .nombre(response.getNombre())
                .sexo(response.getSexo())
                .primero(response.getPrimero())
                .cuit(response.getCuit())
                .cbu(response.getCbu())
                .password(response.getPassword())
                .hpum(response.getHpum())
                .numeroPrefijo(response.getNumeroPrefijo())
                .numeroPosfijo(response.getNumeroPosfijo())
                .guaraniPersona(response.getGuaraniPersona())
                .build();
    }

    private PersonaCoreResponse toResponse(PersonaCore domain) {
        if (domain == null) {
            return null;
        }
        return PersonaCoreResponse.builder()
                .uniqueId(domain.getUniqueId())
                .personaId(domain.getPersonaId())
                .documentoId(domain.getDocumentoId())
                .apellido(domain.getApellido())
                .nombre(domain.getNombre())
                .sexo(domain.getSexo())
                .primero(domain.getPrimero())
                .cuit(domain.getCuit())
                .cbu(domain.getCbu())
                .password(domain.getPassword())
                .hpum(domain.getHpum())
                .numeroPrefijo(domain.getNumeroPrefijo())
                .numeroPosfijo(domain.getNumeroPosfijo())
                .guaraniPersona(domain.getGuaraniPersona())
                .build();
    }

    private DomicilioCore toDomain(DomicilioCoreResponse response) {
        if (response == null) {
            return null;
        }
        return DomicilioCore.builder()
                .domicilioId(response.getDomicilioId())
                .personaId(response.getPersonaId())
                .documentoId(response.getDocumentoId())
                .fecha(response.getFecha())
                .calle(response.getCalle())
                .puerta(response.getPuerta())
                .piso(response.getPiso())
                .dpto(response.getDpto())
                .telefono(response.getTelefono())
                .movil(response.getMovil())
                .observaciones(response.getObservaciones())
                .codigoPostal(response.getCodigoPostal())
                .facultadId(response.getFacultadId())
                .provinciaId(response.getProvinciaId())
                .localidadId(response.getLocalidadId())
                .emailPersonal(response.getEmailPersonal())
                .emailInstitucional(response.getEmailInstitucional())
                .laboral(response.getLaboral())
                .emailPagador(response.getEmailPagador())
                .build();
    }

    private DomicilioCoreResponse toResponse(DomicilioCore domain) {
        if (domain == null) {
            return null;
        }
        return DomicilioCoreResponse.builder()
                .domicilioId(domain.getDomicilioId())
                .personaId(domain.getPersonaId())
                .documentoId(domain.getDocumentoId())
                .fecha(domain.getFecha())
                .calle(domain.getCalle())
                .puerta(domain.getPuerta())
                .piso(domain.getPiso())
                .dpto(domain.getDpto())
                .telefono(domain.getTelefono())
                .movil(domain.getMovil())
                .observaciones(domain.getObservaciones())
                .codigoPostal(domain.getCodigoPostal())
                .facultadId(domain.getFacultadId())
                .provinciaId(domain.getProvinciaId())
                .localidadId(domain.getLocalidadId())
                .emailPersonal(domain.getEmailPersonal())
                .emailInstitucional(domain.getEmailInstitucional())
                .laboral(domain.getLaboral())
                .emailPagador(domain.getEmailPagador())
                .build();
    }
}

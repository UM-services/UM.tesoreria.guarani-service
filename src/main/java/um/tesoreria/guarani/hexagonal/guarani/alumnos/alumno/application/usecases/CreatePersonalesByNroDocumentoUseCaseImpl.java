package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPersona;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.CreatePersonalesResult;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.PersonaCore;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.in.CreatePersonalesByNroDocumentoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.in.GetAlumnosByNroDocumentoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.out.AlumnoPropuestaGateway;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.out.CreatePersonalesPort;

import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class CreatePersonalesByNroDocumentoUseCaseImpl implements CreatePersonalesByNroDocumentoUseCase {

    private static final String SIN_VALOR = "";

    private final GetAlumnosByNroDocumentoUseCase getAlumnosByNroDocumentoUseCase;
    private final CreatePersonalesPort createPersonalesPort;
    private final AlumnoPropuestaGateway alumnoPropuestaGateway;

    @Override
    public List<CreatePersonalesResult> createPersonalesByNroDocumento(String nroDocumento) {
        log.debug("Creating personales for document: {}", nroDocumento);

        List<AlumnoGuarani> alumnos = getAlumnosByNroDocumentoUseCase.getByNroDocumento(nroDocumento);
        if (alumnos == null || alumnos.isEmpty()) {
            return List.of();
        }

        List<CreatePersonalesResult> created = new ArrayList<>();
        for (AlumnoGuarani alumno : alumnos) {
            var alumnoFull = createPersonalesPort.createPersonales(alumno);
            if (alumnoFull == null) {
                log.error("El puerto de personales no devolvió respuesta para el alumno {}", alumno.getAlumno());
                continue;
            }
            if (!alumnoFull.esCreado()) {
                log.warn("No se crearon los personales del alumno {}", alumno.getAlumno());
                created.add(alumnoFull);
                continue;
            }
            if (alumno.getPropuesta() != null) {
                alumnoPropuestaGateway.findByPropuestaId(alumno.getPropuesta())
                        .ifPresent(alumnoFull::setPropuestaGuarani);
            }
            verificarNumeroDocumentoGuardado(alumno.getPersonaRel(), alumnoFull.getPersona());
            created.add(alumnoFull);
        }
        log.debug("Alumnos creados: {}", created.size());
        return created;
    }

    private void verificarNumeroDocumentoGuardado(AlumnoPersona personaGuarani, PersonaCore persona) {
        if (personaGuarani == null || persona == null) {
            return;
        }
        String prefijo = valor(personaGuarani.getNumeroPrefijo());
        String posfijo = valor(personaGuarani.getNumeroPosfijo());
        Long guaraniPersona = personaGuarani.getPersona() == null ? null : personaGuarani.getPersona().longValue();

        boolean guardado = prefijo.equals(valor(persona.getNumeroPrefijo()))
                && posfijo.equals(valor(persona.getNumeroPosfijo()))
                && (guaraniPersona == null || guaraniPersona.equals(persona.getGuaraniPersona()));
        if (!guardado) {
            log.warn("core devolvió la persona {} con prefijo '{}' posfijo '{}' guaraniPersona {}, pero se envió prefijo '{}' posfijo '{}' guaraniPersona {}. "
                            + "Verificar que tesoreria-core-service tenga el mapeo de numeroPrefijo/numeroPosfijo/guaraniPersona en create/personales",
                    persona.getUniqueId(), persona.getNumeroPrefijo(), persona.getNumeroPosfijo(), persona.getGuaraniPersona(),
                    prefijo, posfijo, guaraniPersona);
        }
    }

    private static String valor(String value) {
        return value == null ? SIN_VALOR : value;
    }

}

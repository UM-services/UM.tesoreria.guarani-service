package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPersona;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPersonaContacto;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPersonaDocumento;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPersonaRequisito;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPersonaRequisitoPresentado;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPersonaRequisitoTipo;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPersonaTipoDocumento;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.ports.out.AlumnoGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.persistence.mapper.AlumnoGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.persistence.repository.JpaAlumnoGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.ports.in.FindPersonaGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.ports.in.FindPersonaDocumentosByNroDocumentoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.ports.in.GetAllPropuestasUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.ports.in.FindPropuestaAspiraResumenByPropuestaInUseCase;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class JpaAlumnoGuaraniRepositoryAdapter implements AlumnoGuaraniRepository {

    private final JpaAlumnoGuaraniRepository jpaAlumnoGuaraniRepository;
    private final AlumnoGuaraniMapper mapper;
    private final FindPersonaGuaraniUseCase findPersonaGuaraniUseCase;
    private final FindPersonaDocumentosByNroDocumentoUseCase findPersonaDocumentosByNroDocumentoUseCase;
    private final GetAllPropuestasUseCase getAllPropuestasUseCase;
    private final FindPropuestaAspiraResumenByPropuestaInUseCase findPropuestaAspiraResumenByPropuestaInUseCase;

    @Override
    public Optional<AlumnoGuarani> findByAlumnoId(Integer alumnoId) {
        return jpaAlumnoGuaraniRepository.findById(alumnoId)
                .map(mapper::toDomain)
                .map(this::enrichPersona);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlumnoGuarani> findAllByPropuestaTipo(Integer propuestaTipo) {
        Set<Integer> propuestas = new HashSet<>();
        for (var propuesta : getAllPropuestasUseCase.getAll()) {
            if (propuestaTipo.equals(propuesta.getPropuestaTipo())) {
                propuestas.add(propuesta.getPropuesta());
            }
        }
        return jpaAlumnoGuaraniRepository.findAll().stream()
                .filter(alumno -> propuestas.contains(alumno.getPropuesta()))
                .map(mapper::toDomain)
                .map(this::enrichPersona)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlumnoGuarani> findAllByPropuestaTipoAndFechaInscripcionAfter(Integer propuestaTipo, LocalDate fechaLimite) {
        Set<Integer> propuestas = new HashSet<>();
        for (var propuesta : getAllPropuestasUseCase.getAll()) {
            if (propuestaTipo.equals(propuesta.getPropuestaTipo())) {
                propuestas.add(propuesta.getPropuesta());
            }
        }
        Set<Integer> propuestasConInscripcion = new HashSet<>();
        for (var resumen : findPropuestaAspiraResumenByPropuestaInUseCase.findByPropuestaIn(propuestas)) {
            if (propuestas.contains(resumen.getPropuesta())
                    && resumen.getFechaInscripcion() != null
                    && resumen.getFechaInscripcion().isAfter(fechaLimite)) {
                propuestasConInscripcion.add(resumen.getPropuesta());
            }
        }
        return jpaAlumnoGuaraniRepository.findAll().stream()
                .filter(alumno -> propuestasConInscripcion.contains(alumno.getPropuesta()))
                .map(mapper::toDomain)
                .map(this::enrichPersona)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlumnoGuarani> findAllByNroDocumento(String nroDocumento) {
        var documentos = findPersonaDocumentosByNroDocumentoUseCase.findByNroDocumento(nroDocumento);
        Set<Integer> personas = new HashSet<>();
        for (var documento : documentos) {
            if (documento.getPersona() != null) {
                personas.add(documento.getPersona());
            }
        }
        if (personas.isEmpty()) {
            return List.of();
        }
        List<AlumnoGuarani> alumnos = new ArrayList<>(jpaAlumnoGuaraniRepository.findAllByPersonaIn(personas).stream()
                .map(mapper::toDomain)
                .map(this::enrichPersona)
                .toList());
        Set<Integer> personasConAlumno = new HashSet<>();
        for (AlumnoGuarani alumno : alumnos) {
            if (alumno.getPersona() != null) {
                personasConAlumno.add(alumno.getPersona());
            }
        }
        for (Integer personaId : personas) {
            if (!personasConAlumno.contains(personaId)) {
                var alumno = enrichPersona(AlumnoGuarani.builder().persona(personaId).build());
                if (alumno.getPersonaRel() != null) {
                    alumnos.add(alumno);
                }
            }
        }
        return alumnos;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlumnoGuarani> findAllByPropuestaInAndUbicacion(Collection<Integer> propuestas, Integer ubicacion) {
        if (propuestas == null || propuestas.isEmpty() || ubicacion == null) {
            return List.of();
        }
        return jpaAlumnoGuaraniRepository.findAllByPropuestaInAndUbicacion(propuestas, ubicacion).stream()
                .map(mapper::toDomain)
                .map(this::enrichPersona)
                .toList();
    }

    private AlumnoGuarani enrichPersona(AlumnoGuarani alumno) {
        if (alumno == null || alumno.getPersona() == null) {
            return alumno;
        }
        var personaOptional = findPersonaGuaraniUseCase.findByPersonaId(alumno.getPersona());
        personaOptional.ifPresent(persona -> {
            var documentoValue = persona.getDocumentoPrincipalRel();
            AlumnoPersonaDocumento documento = null;
            if (documentoValue != null) {
                var tipoValue = documentoValue.getTipoDocumentoRel();
                AlumnoPersonaTipoDocumento tipo = tipoValue == null ? null : AlumnoPersonaTipoDocumento.builder()
                        .tipoDocumento(tipoValue.getTipoDocumento())
                        .descripcion(tipoValue.getDescripcion())
                        .descAbreviada(tipoValue.getDescAbreviada())
                        .ordenPrincipal(tipoValue.getOrdenPrincipal())
                        .habilitaInscripcion(tipoValue.getHabilitaInscripcion())
                        .tipoDeDato(tipoValue.getTipoDeDato())
                        .puedeEliminarse(tipoValue.getPuedeEliminarse())
                        .expRegularValidacion(tipoValue.getExpRegularValidacion())
                        .expRegularMensaje(tipoValue.getExpRegularMensaje())
                        .build();
                documento = AlumnoPersonaDocumento.builder()
                        .documento(documentoValue.getDocumento())
                        .persona(documentoValue.getPersona())
                        .paisDocumento(documentoValue.getPaisDocumento())
                        .tipoDocumento(documentoValue.getTipoDocumento())
                        .tipoDocumentoRel(tipo)
                        .nroDocumento(documentoValue.getNroDocumento())
                        .fechaOtorgamiento(documentoValue.getFechaOtorgamiento())
                        .fechaVencimiento(documentoValue.getFechaVencimiento())
                        .validadoConRenaper(documentoValue.getValidadoConRenaper())
                        .build();
            }
            List<AlumnoPersonaContacto> contactos = new ArrayList<>();
            if (persona.getContactos() != null) {
                for (var contacto : persona.getContactos()) {
                    contactos.add(AlumnoPersonaContacto.builder()
                            .personaContacto(contacto.getPersonaContacto())
                            .persona(contacto.getPersona())
                            .contactoTipo(contacto.getContactoTipo())
                            .otrosContactos(contacto.getOtrosContactos())
                            .email(contacto.getEmail())
                            .telefonoCodigoArea(contacto.getTelefonoCodigoArea())
                            .telefonoNumero(contacto.getTelefonoNumero())
                            .build());
                }
            }
            List<AlumnoPersonaRequisitoPresentado> requisitos = new ArrayList<>();
            if (persona.getRequisitosPresentados() != null) {
                for (var requisitoPresentado : persona.getRequisitosPresentados()) {
                    var requisitoValue = requisitoPresentado.getRequisitoRel();
                    AlumnoPersonaRequisito requisito = null;
                    if (requisitoValue != null) {
                        var tipoValue = requisitoValue.getRequisitoTipoRel();
                        AlumnoPersonaRequisitoTipo tipo = tipoValue == null ? null : AlumnoPersonaRequisitoTipo.builder()
                                .requisitoTipo(tipoValue.getRequisitoTipo())
                                .nombre(tipoValue.getNombre())
                                .descripcion(tipoValue.getDescripcion())
                                .regla(tipoValue.getRegla())
                                .publico(tipoValue.getPublico())
                                .icono(tipoValue.getIcono())
                                .build();
                        requisito = AlumnoPersonaRequisito.builder()
                                .requisito(requisitoValue.getRequisito())
                                .nombre(requisitoValue.getNombre())
                                .requisitoTipo(requisitoValue.getRequisitoTipo())
                                .requisitoTipoRel(tipo)
                                .requisitoSubordinadoDe(requisitoValue.getRequisitoSubordinadoDe())
                                .descripcion(requisitoValue.getDescripcion())
                                .regla(requisitoValue.getRegla())
                                .cacheable(requisitoValue.getCacheable())
                                .requisitoIngreso(requisitoValue.getRequisitoIngreso())
                                .activo(requisitoValue.getActivo())
                                .tipoDocumentoDigital(requisitoValue.getTipoDocumentoDigital())
                                .requisitoEgreso(requisitoValue.getRequisitoEgreso())
                                .aplicaABecas(requisitoValue.getAplicaABecas())
                                .build();
                    }
                    requisitos.add(AlumnoPersonaRequisitoPresentado.builder()
                            .requisitoPresentado(requisitoPresentado.getRequisitoPresentado())
                            .persona(requisitoPresentado.getPersona())
                            .requisito(requisitoPresentado.getRequisito())
                            .fechaPresentacion(requisitoPresentado.getFechaPresentacion())
                            .fechaVencimiento(requisitoPresentado.getFechaVencimiento())
                            .fechaAlta(requisitoPresentado.getFechaAlta())
                            .requisitoDigital(requisitoPresentado.getRequisitoDigital())
                            .observaciones(requisitoPresentado.getObservaciones())
                            .requisitoRel(requisito)
                            .build());
                }
            }
            alumno.setPersonaRel(AlumnoPersona.builder()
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
                    .documentoPrincipalRel(documento)
                    .numeroPrefijo(persona.getNumeroPrefijo())
                    .numeroPosfijo(persona.getNumeroPosfijo())
                    .contactos(contactos)
                    .requisitosPresentados(requisitos)
                    .usuario(persona.getUsuario())
                    .clave(persona.getClave())
                    .fechaVencimientoClave(persona.getFechaVencimientoClave())
                    .autenticacion(persona.getAutenticacion())
                    .bloqueado(persona.getBloqueado())
                    .token(persona.getToken())
                    .tokenAlta(persona.getTokenAlta())
                    .emailTemporal(persona.getEmailTemporal())
                    .emailValido(persona.getEmailValido())
                    .idImagen(persona.getIdImagen())
                    .tipoUsuarioInicial(persona.getTipoUsuarioInicial())
                    .pertenecePuebloOriginario(persona.getPertenecePuebloOriginario())
                    .puebloOriginario(persona.getPuebloOriginario())
                    .puebloOriginarioOtro(persona.getPuebloOriginarioOtro())
                    .araiIdentificadorSso(persona.getAraiIdentificadorSso())
                    .araiUuid(persona.getAraiUuid())
                    .build());
        });
        return alumno;
    }
}

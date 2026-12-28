package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.ports.in.FindPersonaGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.AspiranteContacto;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.AspiranteDocumento;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.AspirantePersona;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.AspiranteRequisito;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.AspiranteRequisitoPresentado;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.AspiranteRequisitoTipo;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.AspiranteTipoDocumento;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.PropuestaAspiraGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.PropuestaAspiraResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.ports.out.PropuestaAspiraGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.infrastructure.persistence.entity.PropuestaAspiraGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.infrastructure.persistence.mapper.PropuestaAspiraGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.infrastructure.persistence.repository.JpaPropuestaAspiraGuaraniRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaPropuestaAspiraGuaraniRepositoryAdapter implements PropuestaAspiraGuaraniRepository {

    private final JpaPropuestaAspiraGuaraniRepository jpaPropuestaAspiraGuaraniRepository;
    private final PropuestaAspiraGuaraniMapper mapper;
    private final FindPersonaGuaraniUseCase findPersonaGuaraniUseCase;

    @Override
    public Optional<PropuestaAspiraGuarani> findByPropuestaAspiraId(Integer propuestaAspiraId) {
        return jpaPropuestaAspiraGuaraniRepository.findById(propuestaAspiraId)
                .map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropuestaAspiraGuarani> findAllByPropuestaAndUbicacionAndFechaInscripcionFromAndAnioAcademico(
            Integer propuesta, Integer ubicacion, LocalDate fechaDesde, Integer anioAcademico) {
        return jpaPropuestaAspiraGuaraniRepository
                .findAllByPropuestaAndUbicacionAndFechaInscripcionGreaterThanEqualAndAnioAcademico(
                        propuesta, ubicacion, fechaDesde, toAnioAcademico(anioAcademico))
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropuestaAspiraGuarani> findAllByAnioAcademicoAndPropuestaIn(
            Integer anioAcademico, Collection<Integer> propuestas) {
        if (anioAcademico == null || propuestas == null || propuestas.isEmpty()) {
            return List.of();
        }
        return jpaPropuestaAspiraGuaraniRepository
                .findAllByAnioAcademicoAndPropuestaIn(toAnioAcademico(anioAcademico), propuestas)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<PropuestaAspiraResumen> findAllResumenByPropuestaIn(Collection<Integer> propuestas) {
        if (propuestas == null || propuestas.isEmpty()) {
            return List.of();
        }
        return jpaPropuestaAspiraGuaraniRepository.findAllByPropuestaIn(propuestas).stream()
                .map(entity -> PropuestaAspiraResumen.builder()
                        .propuesta(entity.getPropuesta())
                        .fechaInscripcion(entity.getFechaInscripcion())
                        .build())
                .toList();
    }

    private PropuestaAspiraGuarani toDomain(PropuestaAspiraGuaraniEntity entity) {
        PropuestaAspiraGuarani domain = mapper.toDomain(entity);
        if (domain == null || domain.getPersona() == null) {
            return domain;
        }
        findPersonaGuaraniUseCase.findByPersonaId(domain.getPersona()).ifPresent(persona -> {
            var documentoValue = persona.getDocumentoPrincipalRel();
            AspiranteDocumento documento = null;
            if (documentoValue != null) {
                var tipoValue = documentoValue.getTipoDocumentoRel();
                AspiranteTipoDocumento tipo = tipoValue == null ? null : AspiranteTipoDocumento.builder()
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
                documento = AspiranteDocumento.builder()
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
            List<AspiranteContacto> contactos = new ArrayList<>();
            if (persona.getContactos() != null) {
                for (var contacto : persona.getContactos()) {
                    contactos.add(AspiranteContacto.builder()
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
            List<AspiranteRequisitoPresentado> requisitos = new ArrayList<>();
            if (persona.getRequisitosPresentados() != null) {
                for (var requisitoPresentado : persona.getRequisitosPresentados()) {
                    var requisitoValue = requisitoPresentado.getRequisitoRel();
                    AspiranteRequisito requisito = null;
                    if (requisitoValue != null) {
                        var tipoValue = requisitoValue.getRequisitoTipoRel();
                        AspiranteRequisitoTipo tipo = tipoValue == null ? null : AspiranteRequisitoTipo.builder()
                                .requisitoTipo(tipoValue.getRequisitoTipo())
                                .nombre(tipoValue.getNombre())
                                .descripcion(tipoValue.getDescripcion())
                                .regla(tipoValue.getRegla())
                                .publico(tipoValue.getPublico())
                                .icono(tipoValue.getIcono())
                                .build();
                        requisito = AspiranteRequisito.builder()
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
                    requisitos.add(AspiranteRequisitoPresentado.builder()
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
            domain.setPersonaRel(AspirantePersona.builder()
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
        return domain;
    }

    private static BigDecimal toAnioAcademico(Integer anioAcademico) {
        return Objects.isNull(anioAcademico) ? null : BigDecimal.valueOf(anioAcademico);
    }
}

package um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaContactoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaDocumentoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaRequisitoPresentadoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaRequisitoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaRequisitoTipoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaTipoDocumentoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.ports.out.PersonaGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.infrastructure.persistence.entity.PersonaGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.infrastructure.persistence.mapper.PersonaGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.infrastructure.persistence.repository.JpaPersonaGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaContacto.domain.ports.in.GetPersonaContactosByPersonaUseCase;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.ports.in.FindPersonaDocumentoGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.requisitos.requisitoPresentado.domain.ports.in.FindRequisitosPresentadosByPersonaUseCase;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaPersonaGuaraniRepositoryAdapter implements PersonaGuaraniRepository {

    private final JpaPersonaGuaraniRepository jpaPersonaGuaraniRepository;
    private final PersonaGuaraniMapper mapper;
    private final FindPersonaDocumentoGuaraniUseCase findPersonaDocumentoGuaraniUseCase;
    private final GetPersonaContactosByPersonaUseCase getPersonaContactosByPersonaUseCase;
    private final FindRequisitosPresentadosByPersonaUseCase findRequisitosPresentadosByPersonaUseCase;

    @Override
    public Optional<PersonaGuarani> findByPersonaId(Integer personaId) {
        return jpaPersonaGuaraniRepository.findById(personaId)
                .map(this::toDomain);
    }

    private PersonaGuarani toDomain(PersonaGuaraniEntity entity) {
        PersonaGuarani domain = mapper.toDomain(entity);
        if (domain == null) {
            return null;
        }
        if (domain.getDocumentoPrincipal() != null) {
            var documentoOptional = findPersonaDocumentoGuaraniUseCase.findByDocumento(domain.getDocumentoPrincipal());
            if (documentoOptional.isPresent()) {
                var documento = documentoOptional.get();
                var tipoValue = documento.getTipoDocumentoRel();
                PersonaTipoDocumentoResumen tipo = tipoValue == null ? null : PersonaTipoDocumentoResumen.builder()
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
                domain.setDocumentoPrincipalRel(PersonaDocumentoResumen.builder()
                        .documento(documento.getDocumento())
                        .persona(documento.getPersona())
                        .paisDocumento(documento.getPaisDocumento())
                        .tipoDocumento(documento.getTipoDocumento())
                        .tipoDocumentoRel(tipo)
                        .nroDocumento(documento.getNroDocumento())
                        .fechaOtorgamiento(documento.getFechaOtorgamiento())
                        .fechaVencimiento(documento.getFechaVencimiento())
                        .validadoConRenaper(documento.getValidadoConRenaper())
                        .build());
            }
        }
        if (domain.getPersona() != null) {
            List<PersonaContactoResumen> contactos = new ArrayList<>();
            for (var contacto : getPersonaContactosByPersonaUseCase.getByPersona(domain.getPersona())) {
                contactos.add(PersonaContactoResumen.builder()
                        .personaContacto(contacto.getPersonaContacto())
                        .persona(contacto.getPersona())
                        .contactoTipo(contacto.getContactoTipo())
                        .otrosContactos(contacto.getOtrosContactos())
                        .email(contacto.getEmail())
                        .telefonoCodigoArea(contacto.getTelefonoCodigoArea())
                        .telefonoNumero(contacto.getTelefonoNumero())
                        .build());
            }
            domain.setContactos(contactos);

            List<PersonaRequisitoPresentadoResumen> requisitos = new ArrayList<>();
            for (var requisitoPresentado : findRequisitosPresentadosByPersonaUseCase.findByPersona(domain.getPersona())) {
                var requisitoValue = requisitoPresentado.getRequisitoRel();
                PersonaRequisitoResumen requisito = null;
                if (requisitoValue != null) {
                    var tipoValue = requisitoValue.getRequisitoTipoRel();
                    PersonaRequisitoTipoResumen tipo = tipoValue == null ? null : PersonaRequisitoTipoResumen.builder()
                            .requisitoTipo(tipoValue.getRequisitoTipo())
                            .nombre(tipoValue.getNombre())
                            .descripcion(tipoValue.getDescripcion())
                            .regla(tipoValue.getRegla())
                            .publico(tipoValue.getPublico())
                            .icono(tipoValue.getIcono())
                            .build();
                    requisito = PersonaRequisitoResumen.builder()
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
                requisitos.add(PersonaRequisitoPresentadoResumen.builder()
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
            domain.setRequisitosPresentados(requisitos);
        }
        return domain;
    }
}

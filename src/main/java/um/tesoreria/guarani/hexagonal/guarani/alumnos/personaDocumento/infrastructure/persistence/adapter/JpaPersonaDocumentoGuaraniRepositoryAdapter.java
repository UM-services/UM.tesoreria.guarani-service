package um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.model.PersonaDocumentoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.model.TipoDocumentoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.ports.out.PersonaDocumentoGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.infrastructure.persistence.entity.PersonaDocumentoGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.infrastructure.persistence.mapper.PersonaDocumentoGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.infrastructure.persistence.repository.JpaPersonaDocumentoGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.tipoDocumento.domain.ports.in.GetAllTipoDocumentosUseCase;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaPersonaDocumentoGuaraniRepositoryAdapter implements PersonaDocumentoGuaraniRepository {

    private final JpaPersonaDocumentoGuaraniRepository jpaPersonaDocumentoGuaraniRepository;
    private final PersonaDocumentoGuaraniMapper mapper;
    private final GetAllTipoDocumentosUseCase getAllTipoDocumentosUseCase;

    @Override
    public Optional<PersonaDocumentoGuarani> findByDocumento(Integer documento) {
        return jpaPersonaDocumentoGuaraniRepository.findById(documento)
                .map(this::toDomain);
    }

    @Override
    public List<PersonaDocumentoGuarani> findAllByNroDocumento(String nroDocumento) {
        return jpaPersonaDocumentoGuaraniRepository.findAllByNroDocumento(nroDocumento).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<PersonaDocumentoGuarani> findAllByDigitosNroDocumento(String digitos) {
        return jpaPersonaDocumentoGuaraniRepository.findAllByDigitosNroDocumento(digitos).stream()
                .map(this::toDomain)
                .toList();
    }

    private PersonaDocumentoGuarani toDomain(PersonaDocumentoGuaraniEntity entity) {
        PersonaDocumentoGuarani domain = mapper.toDomain(entity);
        if (domain == null || domain.getTipoDocumento() == null) {
            return domain;
        }
        for (var tipo : getAllTipoDocumentosUseCase.getAll()) {
            if (Objects.equals(tipo.getTipoDocumento(), domain.getTipoDocumento())) {
                domain.setTipoDocumentoRel(TipoDocumentoResumen.builder()
                        .tipoDocumento(tipo.getTipoDocumento())
                        .descripcion(tipo.getDescripcion())
                        .descAbreviada(tipo.getDescAbreviada())
                        .ordenPrincipal(tipo.getOrdenPrincipal())
                        .habilitaInscripcion(tipo.getHabilitaInscripcion())
                        .tipoDeDato(tipo.getTipoDeDato())
                        .puedeEliminarse(tipo.getPuedeEliminarse())
                        .expRegularValidacion(tipo.getExpRegularValidacion())
                        .expRegularMensaje(tipo.getExpRegularMensaje())
                        .build());
                break;
            }
        }
        return domain;
    }
}

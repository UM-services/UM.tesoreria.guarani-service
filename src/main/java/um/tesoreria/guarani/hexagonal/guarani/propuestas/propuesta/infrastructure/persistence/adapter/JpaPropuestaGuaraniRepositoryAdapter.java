package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.PropuestaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.PropuestaResponsableAcademicaResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.PropuestaTipoResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.ResponsableAcademicaResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.ports.out.PropuestaGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.infrastructure.persistence.entity.PropuestaGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.infrastructure.persistence.mapper.PropuestaGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.infrastructure.persistence.repository.JpaPropuestaGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.ports.in.GetPropuestasResponsableAcademicaByPropuestaUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaTipo.domain.ports.in.GetAllPropuestaTiposUseCase;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaPropuestaGuaraniRepositoryAdapter implements PropuestaGuaraniRepository {

    private final JpaPropuestaGuaraniRepository jpaPropuestaGuaraniRepository;
    private final PropuestaGuaraniMapper mapper;
    private final GetAllPropuestaTiposUseCase getAllPropuestaTiposUseCase;
    private final GetPropuestasResponsableAcademicaByPropuestaUseCase getPropuestasResponsableAcademicaByPropuestaUseCase;

    @Override
    @Transactional(readOnly = true)
    public Optional<PropuestaGuarani> findByPropuestaId(Integer propuestaId) {
        return jpaPropuestaGuaraniRepository.findById(propuestaId)
                .map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropuestaGuarani> findAll() {
        return jpaPropuestaGuaraniRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropuestaGuarani> findAllByPropuestaTipo(Integer propuestaTipo) {
        return jpaPropuestaGuaraniRepository.findAllByPropuestaTipo(propuestaTipo).stream()
                .map(this::toDomain)
                .toList();
    }

    private PropuestaGuarani toDomain(PropuestaGuaraniEntity entity) {
        PropuestaGuarani domain = mapper.toDomain(entity);
        if (domain == null) {
            return null;
        }
        if (domain.getPropuestaTipo() != null) {
            for (var tipo : getAllPropuestaTiposUseCase.getAll()) {
                if (Objects.equals(tipo.getPropuestaTipo(), domain.getPropuestaTipo())) {
                    domain.setPropuestaTipoRel(PropuestaTipoResumen.builder()
                            .propuestaTipo(tipo.getPropuestaTipo())
                            .descripcion(tipo.getDescripcion())
                            .otorgaTitulo(tipo.getOtorgaTitulo())
                            .reportaAraucano(tipo.getReportaAraucano())
                            .permiteMatricular(tipo.getPermiteMatricular())
                            .permiteInscribir(tipo.getPermiteInscribir())
                            .controlRegularidad(tipo.getControlRegularidad())
                            .disponibleEnAutogestion(tipo.getDisponibleEnAutogestion())
                            .informarMovilidadInternacional(tipo.getInformarMovilidadInternacional())
                            .build());
                    break;
                }
            }
        }
        List<PropuestaResponsableAcademicaResumen> responsables = new ArrayList<>();
        for (var row : getPropuestasResponsableAcademicaByPropuestaUseCase.getByPropuesta(domain.getPropuesta())) {
            var responsableValue = row.getResponsableAcademicaRel();
            ResponsableAcademicaResumen responsable = responsableValue == null ? null : ResponsableAcademicaResumen.builder()
                    .responsableAcademica(responsableValue.getResponsableAcademica())
                    .nombre(responsableValue.getNombre())
                    .codigo(responsableValue.getCodigo())
                    .responsableAcademicaTipo(responsableValue.getResponsableAcademicaTipo())
                    .institucion(responsableValue.getInstitucion())
                    .institucionAraucano(responsableValue.getInstitucionAraucano())
                    .calle(responsableValue.getCalle())
                    .numero(responsableValue.getNumero())
                    .localidad(responsableValue.getLocalidad())
                    .codigoPostal(responsableValue.getCodigoPostal())
                    .telefono(responsableValue.getTelefono())
                    .fax(responsableValue.getFax())
                    .email(responsableValue.getEmail())
                    .entidad(responsableValue.getEntidad())
                    .build();
            responsables.add(PropuestaResponsableAcademicaResumen.builder()
                    .propuesta(row.getPropuesta())
                    .responsableAcademica(row.getResponsableAcademica())
                    .responsableAcademicaRel(responsable)
                    .informaAraucanoCodigoUa(row.getInformaAraucanoCodigoUa())
                    .build());
        }
        domain.setResponsablesAcademicas(responsables);
        return domain;
    }
}

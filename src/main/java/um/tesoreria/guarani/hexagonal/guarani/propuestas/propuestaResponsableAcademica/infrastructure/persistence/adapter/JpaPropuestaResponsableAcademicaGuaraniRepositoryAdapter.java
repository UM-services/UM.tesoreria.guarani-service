package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.guarani.hexagonal.guarani.academicas.responsableAcademica.domain.ports.in.FindResponsableAcademicaGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.ports.in.FindPropuestaGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.ports.in.GetPropuestasByPropuestaTipoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model.PropuestaResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model.PropuestaResponsableAcademicaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model.PropuestaResponsableResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model.PropuestaTipoResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model.ResponsableAcademicaResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.ports.out.PropuestaResponsableAcademicaGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.infrastructure.persistence.entity.PropuestaResponsableAcademicaGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.infrastructure.persistence.mapper.PropuestaResponsableAcademicaGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.infrastructure.persistence.repository.JpaPropuestaResponsableAcademicaGuaraniRepository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class JpaPropuestaResponsableAcademicaGuaraniRepositoryAdapter
        implements PropuestaResponsableAcademicaGuaraniRepository {

    private final JpaPropuestaResponsableAcademicaGuaraniRepository repository;
    private final PropuestaResponsableAcademicaGuaraniMapper mapper;
    private final FindResponsableAcademicaGuaraniUseCase findResponsableAcademicaGuaraniUseCase;
    private final ObjectProvider<FindPropuestaGuaraniUseCase> propuestaProvider;
    private final ObjectProvider<GetPropuestasByPropuestaTipoUseCase> propuestasTipoProvider;

    @Override
    @Transactional(readOnly = true)
    public List<PropuestaResponsableAcademicaGuarani> findAllByResponsableAcademica(Integer responsableAcademica) {
        return repository.findAllByResponsableAcademica(responsableAcademica).stream()
                .map(entity -> toDomain(entity, true))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropuestaResponsableAcademicaGuarani> findAllByPropuesta(Integer propuesta) {
        return repository.findAllByPropuesta(propuesta).stream()
                .map(entity -> toDomain(entity, false))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropuestaResponsableAcademicaGuarani> findAllByResponsableAcademicaAndPropuestaTipo(
            Integer responsableAcademica, Integer propuestaTipo) {
        Set<Integer> propuestas = new HashSet<>();
        for (var propuesta : propuestasTipoProvider.getObject().getByPropuestaTipo(propuestaTipo)) {
            propuestas.add(propuesta.getPropuesta());
        }
        return repository.findAllByResponsableAcademica(responsableAcademica).stream()
                .filter(entity -> propuestas.contains(entity.getPropuesta()))
                .map(entity -> toDomain(entity, true))
                .toList();
    }

    private PropuestaResponsableAcademicaGuarani toDomain(
            PropuestaResponsableAcademicaGuaraniEntity entity, boolean includePropuesta) {
        PropuestaResponsableAcademicaGuarani domain = mapper.toDomain(entity);
        if (domain == null) {
            return null;
        }
        if (entity.getResponsableAcademica() != null) {
            findResponsableAcademicaGuaraniUseCase.findByResponsableAcademica(entity.getResponsableAcademica())
                    .ifPresent(responsable -> domain.setResponsableAcademicaRel(ResponsableAcademicaResumen.builder()
                            .responsableAcademica(responsable.getResponsableAcademica())
                            .nombre(responsable.getNombre())
                            .codigo(responsable.getCodigo())
                            .responsableAcademicaTipo(responsable.getResponsableAcademicaTipo())
                            .institucion(responsable.getInstitucion())
                            .institucionAraucano(responsable.getInstitucionAraucano())
                            .calle(responsable.getCalle())
                            .numero(responsable.getNumero())
                            .localidad(responsable.getLocalidad())
                            .codigoPostal(responsable.getCodigoPostal())
                            .telefono(responsable.getTelefono())
                            .fax(responsable.getFax())
                            .email(responsable.getEmail())
                            .entidad(responsable.getEntidad())
                            .build()));
        }
        if (includePropuesta && entity.getPropuesta() != null) {
            var propuestaOptional = propuestaProvider.getObject().findByPropuestaId(entity.getPropuesta());
            if (propuestaOptional.isPresent()) {
                var propuesta = propuestaOptional.get();
                var tipoValue = propuesta.getPropuestaTipoRel();
                PropuestaTipoResumen tipo = tipoValue == null ? null : PropuestaTipoResumen.builder()
                        .propuestaTipo(tipoValue.getPropuestaTipo())
                        .descripcion(tipoValue.getDescripcion())
                        .otorgaTitulo(tipoValue.getOtorgaTitulo())
                        .reportaAraucano(tipoValue.getReportaAraucano())
                        .permiteMatricular(tipoValue.getPermiteMatricular())
                        .permiteInscribir(tipoValue.getPermiteInscribir())
                        .controlRegularidad(tipoValue.getControlRegularidad())
                        .disponibleEnAutogestion(tipoValue.getDisponibleEnAutogestion())
                        .informarMovilidadInternacional(tipoValue.getInformarMovilidadInternacional())
                        .build();
                List<PropuestaResponsableResumen> responsables = new ArrayList<>();
                if (propuesta.getResponsablesAcademicas() != null) {
                    for (var row : propuesta.getResponsablesAcademicas()) {
                        var responsableValue = row.getResponsableAcademicaRel();
                        ResponsableAcademicaResumen responsable = responsableValue == null ? null
                                : ResponsableAcademicaResumen.builder()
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
                        responsables.add(PropuestaResponsableResumen.builder()
                                .propuesta(row.getPropuesta())
                                .responsableAcademica(row.getResponsableAcademica())
                                .responsableAcademicaRel(responsable)
                                .informaAraucanoCodigoUa(row.getInformaAraucanoCodigoUa())
                                .build());
                    }
                }
                domain.setPropuestaRel(PropuestaResumen.builder()
                        .propuesta(propuesta.getPropuesta())
                        .nombre(propuesta.getNombre())
                        .nombreAbreviado(propuesta.getNombreAbreviado())
                        .codigo(propuesta.getCodigo())
                        .propuestaTipo(propuesta.getPropuestaTipo())
                        .propuestaTipoRel(tipo)
                        .responsablesAcademicas(responsables)
                        .publica(propuesta.getPublica())
                        .documentoAlta(propuesta.getDocumentoAlta())
                        .fechaAlta(propuesta.getFechaAlta())
                        .campoDisciplinar(propuesta.getCampoDisciplinar())
                        .escalaCumplimiento(propuesta.getEscalaCumplimiento())
                        .documentoBaja(propuesta.getDocumentoBaja())
                        .fechaBaja(propuesta.getFechaBaja())
                        .aTermino(propuesta.getATermino())
                        .entidad(propuesta.getEntidad())
                        .estado(propuesta.getEstado())
                        .build());
            }
        }
        return domain;
    }
}

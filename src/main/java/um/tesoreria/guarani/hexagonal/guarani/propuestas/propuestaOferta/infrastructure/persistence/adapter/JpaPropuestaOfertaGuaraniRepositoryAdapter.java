package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaOferta.infrastructure.persistence.adapter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.ports.in.FindPropuestaGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.ports.in.GetPropuestasByPropuestaTipoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaOferta.domain.model.PropuestaOfertaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaOferta.domain.model.PropuestaResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaOferta.domain.model.PropuestaResponsableResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaOferta.domain.model.PropuestaTipoResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaOferta.domain.model.ResponsableAcademicaResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaOferta.domain.ports.out.PropuestaOfertaGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaOferta.infrastructure.persistence.entity.PropuestaOfertaGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaOferta.infrastructure.persistence.mapper.PropuestaOfertaGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaOferta.infrastructure.persistence.repository.JpaPropuestaOfertaGuaraniRepository;

@Component
@RequiredArgsConstructor
public class JpaPropuestaOfertaGuaraniRepositoryAdapter implements PropuestaOfertaGuaraniRepository {

    private final JpaPropuestaOfertaGuaraniRepository repository;
    private final PropuestaOfertaGuaraniMapper mapper;
    private final FindPropuestaGuaraniUseCase findPropuestaGuaraniUseCase;
    private final GetPropuestasByPropuestaTipoUseCase getPropuestasByPropuestaTipoUseCase;

    @Override
    @Transactional(readOnly = true)
    public List<PropuestaOfertaGuarani> findAllByUbicacion(Integer ubicacion) {
        return repository.findAllByUbicacion(ubicacion).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropuestaOfertaGuarani> findAllByUbicacionAndPropuestaTipo(Integer ubicacion, Integer propuestaTipo) {
        Set<Integer> propuestas = new HashSet<>();
        for (var propuesta : getPropuestasByPropuestaTipoUseCase.getByPropuestaTipo(propuestaTipo)) {
            propuestas.add(propuesta.getPropuesta());
        }
        if (propuestas.isEmpty()) {
            return List.of();
        }
        return repository.findAllByUbicacionAndPropuestaIn(ubicacion, propuestas).stream()
                .map(this::toDomain)
                .toList();
    }

    private PropuestaOfertaGuarani toDomain(PropuestaOfertaGuaraniEntity entity) {
        PropuestaOfertaGuarani domain = mapper.toDomain(entity);
        if (domain == null || domain.getPropuesta() == null) {
            return domain;
        }
        findPropuestaGuaraniUseCase.findByPropuestaId(domain.getPropuesta()).ifPresent(propuesta -> {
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
        });
        return domain;
    }
}

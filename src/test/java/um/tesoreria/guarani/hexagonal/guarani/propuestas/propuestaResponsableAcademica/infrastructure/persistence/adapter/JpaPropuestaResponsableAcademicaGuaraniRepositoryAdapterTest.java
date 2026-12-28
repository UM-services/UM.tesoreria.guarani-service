package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.infrastructure.persistence.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import um.tesoreria.guarani.hexagonal.guarani.academicas.responsableAcademica.domain.model.ResponsableAcademicaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.academicas.responsableAcademica.domain.ports.in.FindResponsableAcademicaGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.PropuestaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.PropuestaResponsableAcademicaResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.PropuestaTipoResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.ResponsableAcademicaResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.ports.in.FindPropuestaGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.ports.in.GetPropuestasByPropuestaTipoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model.PropuestaResponsableAcademicaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.infrastructure.persistence.entity.PropuestaResponsableAcademicaGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.infrastructure.persistence.mapper.PropuestaResponsableAcademicaGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.infrastructure.persistence.repository.JpaPropuestaResponsableAcademicaGuaraniRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaPropuestaResponsableAcademicaGuaraniRepositoryAdapterTest {

    @Mock
    private JpaPropuestaResponsableAcademicaGuaraniRepository repository;
    @Mock
    private PropuestaResponsableAcademicaGuaraniMapper mapper;
    @Mock
    private FindResponsableAcademicaGuaraniUseCase findResponsableAcademicaGuaraniUseCase;
    @Mock
    private ObjectProvider<FindPropuestaGuaraniUseCase> propuestaProvider;
    @Mock
    private ObjectProvider<GetPropuestasByPropuestaTipoUseCase> propuestasTipoProvider;
    @Mock
    private FindPropuestaGuaraniUseCase findPropuestaGuaraniUseCase;
    @Mock
    private GetPropuestasByPropuestaTipoUseCase getPropuestasByPropuestaTipoUseCase;

    private JpaPropuestaResponsableAcademicaGuaraniRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new JpaPropuestaResponsableAcademicaGuaraniRepositoryAdapter(repository, mapper,
                findResponsableAcademicaGuaraniUseCase, propuestaProvider, propuestasTipoProvider);
    }

    @Test
    void enrichesResponsableYPropuestaByResponsableAcademica() {
        when(propuestaProvider.getObject()).thenReturn(findPropuestaGuaraniUseCase);
        var entity = PropuestaResponsableAcademicaGuaraniEntity.builder()
                .propuesta(28).responsableAcademica(8).build();
        var domain = PropuestaResponsableAcademicaGuarani.builder()
                .propuesta(28).responsableAcademica(8).build();
        when(repository.findAllByResponsableAcademica(8)).thenReturn(List.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(findResponsableAcademicaGuaraniUseCase.findByResponsableAcademica(8)).thenReturn(Optional.of(
                ResponsableAcademicaGuarani.builder().responsableAcademica(8).nombre("Facultad").codigo("FCE")
                        .email("f@um.edu.ar").entidad(1).build()));
        when(findPropuestaGuaraniUseCase.findByPropuestaId(28)).thenReturn(Optional.of(PropuestaGuarani.builder()
                .propuesta(28).nombre("Licenciatura").propuestaTipo(204)
                .propuestaTipoRel(PropuestaTipoResumen.builder().propuestaTipo(204).descripcion("Grado").build())
                .responsablesAcademicas(List.of(PropuestaResponsableAcademicaResumen.builder()
                        .propuesta(28).responsableAcademica(8).informaAraucanoCodigoUa("S")
                        .responsableAcademicaRel(ResponsableAcademicaResumen.builder()
                                .responsableAcademica(8).nombre("Facultad").codigo("FCE").email("f@um.edu.ar").build())
                        .build()))
                .build()));

        var result = adapter.findAllByResponsableAcademica(8).getFirst();

        assertThat(result.getResponsableAcademicaRel().getNombre()).isEqualTo("Facultad");
        assertThat(result.getResponsableAcademicaRel().getEmail()).isEqualTo("f@um.edu.ar");
        assertThat(result.getPropuestaRel()).isNotNull();
        assertThat(result.getPropuestaRel().getNombre()).isEqualTo("Licenciatura");
        assertThat(result.getPropuestaRel().getPropuestaTipoRel().getDescripcion()).isEqualTo("Grado");
        assertThat(result.getPropuestaRel().getResponsablesAcademicas()).singleElement()
                .satisfies(r -> assertThat(r.getResponsableAcademicaRel().getNombre()).isEqualTo("Facultad"));
    }

    @Test
    void enrichesOnlyResponsableWhenSearchingByPropuesta() {
        var entity = PropuestaResponsableAcademicaGuaraniEntity.builder()
                .propuesta(28).responsableAcademica(8).build();
        var domain = PropuestaResponsableAcademicaGuarani.builder()
                .propuesta(28).responsableAcademica(8).build();
        when(repository.findAllByPropuesta(28)).thenReturn(List.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(findResponsableAcademicaGuaraniUseCase.findByResponsableAcademica(8)).thenReturn(Optional.empty());

        var result = adapter.findAllByPropuesta(28).getFirst();

        assertThat(result.getResponsableAcademicaRel()).isNull();
        assertThat(result.getPropuestaRel()).isNull();
    }

    @Test
    void filtersByPropuestaTipoUsingTheOwnerPort() {
        when(propuestasTipoProvider.getObject()).thenReturn(getPropuestasByPropuestaTipoUseCase);
        when(propuestaProvider.getObject()).thenReturn(findPropuestaGuaraniUseCase);
        var entity28 = PropuestaResponsableAcademicaGuaraniEntity.builder().propuesta(28).responsableAcademica(8).build();
        var entity99 = PropuestaResponsableAcademicaGuaraniEntity.builder().propuesta(99).responsableAcademica(8).build();
        when(getPropuestasByPropuestaTipoUseCase.getByPropuestaTipo(204))
                .thenReturn(List.of(PropuestaGuarani.builder().propuesta(28).build()));
        when(repository.findAllByResponsableAcademica(8)).thenReturn(List.of(entity28, entity99));
        when(mapper.toDomain(entity28)).thenReturn(PropuestaResponsableAcademicaGuarani.builder()
                .propuesta(28).responsableAcademica(8).build());
        when(findResponsableAcademicaGuaraniUseCase.findByResponsableAcademica(8))
                .thenReturn(Optional.of(ResponsableAcademicaGuarani.builder().responsableAcademica(8).build()));
        when(findPropuestaGuaraniUseCase.findByPropuestaId(28)).thenReturn(Optional.empty());

        var result = adapter.findAllByResponsableAcademicaAndPropuestaTipo(8, 204);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getPropuesta()).isEqualTo(28);
    }
}

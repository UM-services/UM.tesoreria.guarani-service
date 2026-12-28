package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.PropuestaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.infrastructure.persistence.entity.PropuestaGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.infrastructure.persistence.mapper.PropuestaGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.infrastructure.persistence.repository.JpaPropuestaGuaraniRepository;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model.PropuestaResponsableAcademicaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.model.ResponsableAcademicaResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaResponsableAcademica.domain.ports.in.GetPropuestasResponsableAcademicaByPropuestaUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaTipo.domain.model.PropuestaTipoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaTipo.domain.ports.in.GetAllPropuestaTiposUseCase;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaPropuestaGuaraniRepositoryAdapterTest {

    @Mock
    private JpaPropuestaGuaraniRepository repository;
    @Mock
    private PropuestaGuaraniMapper mapper;
    @Mock
    private GetAllPropuestaTiposUseCase getAllPropuestaTiposUseCase;
    @Mock
    private GetPropuestasResponsableAcademicaByPropuestaUseCase getPropuestasResponsableAcademicaByPropuestaUseCase;
    @InjectMocks
    private JpaPropuestaGuaraniRepositoryAdapter adapter;

    @Test
    void enrichesTipoYResponsablesAcademicas() {
        var entity = PropuestaGuaraniEntity.builder().propuesta(28).build();
        var domain = PropuestaGuarani.builder().propuesta(28).nombre("Licenciatura").propuestaTipo(204).build();
        when(repository.findById(28)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(getAllPropuestaTiposUseCase.getAll()).thenReturn(List.of(PropuestaTipoGuarani.builder()
                .propuestaTipo(204).descripcion("Grado").otorgaTitulo("S").reportaAraucano("S")
                .permiteMatricular("S").permiteInscribir("S").controlRegularidad("N")
                .disponibleEnAutogestion("S").informarMovilidadInternacional("N").build()));
        when(getPropuestasResponsableAcademicaByPropuestaUseCase.getByPropuesta(28)).thenReturn(List.of(
                PropuestaResponsableAcademicaGuarani.builder().propuesta(28).responsableAcademica(8)
                        .responsableAcademicaRel(ResponsableAcademicaResumen.builder()
                                .responsableAcademica(8).nombre("Facultad").codigo("FCE").email("f@um.edu.ar").build())
                        .informaAraucanoCodigoUa("S").build()));

        var result = adapter.findByPropuestaId(28).orElseThrow();

        assertThat(result.getPropuestaTipoRel()).isNotNull();
        assertThat(result.getPropuestaTipoRel().getDescripcion()).isEqualTo("Grado");
        assertThat(result.getPropuestaTipoRel().getDisponibleEnAutogestion()).isEqualTo("S");
        assertThat(result.getResponsablesAcademicas()).singleElement().satisfies(r -> {
            assertThat(r.getResponsableAcademica()).isEqualTo(8);
            assertThat(r.getInformaAraucanoCodigoUa()).isEqualTo("S");
            assertThat(r.getResponsableAcademicaRel().getNombre()).isEqualTo("Facultad");
            assertThat(r.getResponsableAcademicaRel().getEmail()).isEqualTo("f@um.edu.ar");
        });
    }

    @Test
    void enrichesCollectionsAndLeavesUnknownRelationsNull() {
        var entity = PropuestaGuaraniEntity.builder().propuesta(29).build();
        var domain = PropuestaGuarani.builder().propuesta(29).propuestaTipo(99).build();
        when(repository.findAllByPropuestaTipo(99)).thenReturn(List.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(getAllPropuestaTiposUseCase.getAll()).thenReturn(List.of());
        when(getPropuestasResponsableAcademicaByPropuestaUseCase.getByPropuesta(29)).thenReturn(List.of());

        var result = adapter.findAllByPropuestaTipo(99);

        assertThat(result).containsExactly(domain);
        assertThat(result.getFirst().getPropuestaTipoRel()).isNull();
        assertThat(result.getFirst().getResponsablesAcademicas()).isEmpty();
    }
}

package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaOferta.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.PropuestaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.PropuestaResponsableAcademicaResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.PropuestaTipoResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.model.ResponsableAcademicaResumen;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.ports.in.FindPropuestaGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuesta.domain.ports.in.GetPropuestasByPropuestaTipoUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaOferta.domain.model.PropuestaOfertaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaOferta.infrastructure.persistence.entity.PropuestaOfertaGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaOferta.infrastructure.persistence.mapper.PropuestaOfertaGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaOferta.infrastructure.persistence.repository.JpaPropuestaOfertaGuaraniRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaPropuestaOfertaGuaraniRepositoryAdapterTest {

    @Mock
    private JpaPropuestaOfertaGuaraniRepository repository;
    @Mock
    private PropuestaOfertaGuaraniMapper mapper;
    @Mock
    private FindPropuestaGuaraniUseCase findPropuestaGuaraniUseCase;
    @Mock
    private GetPropuestasByPropuestaTipoUseCase getPropuestasByPropuestaTipoUseCase;
    @InjectMocks
    private JpaPropuestaOfertaGuaraniRepositoryAdapter adapter;

    @Test
    void enrichesThePropuestaResumenFromTheOwnerSlice() {
        var entity = PropuestaOfertaGuaraniEntity.builder().propuesta(28).ubicacion(3).build();
        var domain = PropuestaOfertaGuarani.builder().ubicacion(3).propuesta(28).build();
        when(repository.findAllByUbicacion(3)).thenReturn(List.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(findPropuestaGuaraniUseCase.findByPropuestaId(28)).thenReturn(Optional.of(PropuestaGuarani.builder()
                .propuesta(28).nombre("Licenciatura").nombreAbreviado("Lic").codigo("L").propuestaTipo(204)
                .propuestaTipoRel(PropuestaTipoResumen.builder().propuestaTipo(204).descripcion("Grado")
                        .otorgaTitulo("S").reportaAraucano("S").permiteMatricular("S").permiteInscribir("S")
                        .controlRegularidad("N").disponibleEnAutogestion("S").informarMovilidadInternacional("N").build())
                .responsablesAcademicas(List.of(PropuestaResponsableAcademicaResumen.builder()
                        .propuesta(28).responsableAcademica(8).informaAraucanoCodigoUa("S")
                        .responsableAcademicaRel(ResponsableAcademicaResumen.builder()
                                .responsableAcademica(8).nombre("Facultad").codigo("FCE").email("f@um.edu.ar").build())
                        .build()))
                .build()));

        var result = adapter.findAllByUbicacion(3);

        assertThat(result).containsExactly(domain);
        assertThat(domain.getPropuestaRel()).isNotNull();
        assertThat(domain.getPropuestaRel().getNombre()).isEqualTo("Licenciatura");
        assertThat(domain.getPropuestaRel().getPropuestaTipoRel().getDescripcion()).isEqualTo("Grado");
        assertThat(domain.getPropuestaRel().getResponsablesAcademicas()).singleElement().satisfies(r -> {
            assertThat(r.getResponsableAcademica()).isEqualTo(8);
            assertThat(r.getResponsableAcademicaRel().getNombre()).isEqualTo("Facultad");
        });
    }

    @Test
    void filtersByPropuestaTipoThroughTheOwnerPort() {
        var entity = PropuestaOfertaGuaraniEntity.builder().propuesta(28).ubicacion(3).build();
        var domain = PropuestaOfertaGuarani.builder().ubicacion(3).propuesta(28).build();
        when(getPropuestasByPropuestaTipoUseCase.getByPropuestaTipo(204))
                .thenReturn(List.of(PropuestaGuarani.builder().propuesta(28).build()));
        when(repository.findAllByUbicacionAndPropuestaIn(3, Set.of(28))).thenReturn(List.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(findPropuestaGuaraniUseCase.findByPropuestaId(28)).thenReturn(Optional.empty());

        assertThat(adapter.findAllByUbicacionAndPropuestaTipo(3, 204)).containsExactly(domain);

        when(getPropuestasByPropuestaTipoUseCase.getByPropuestaTipo(999)).thenReturn(List.of());
        assertThat(adapter.findAllByUbicacionAndPropuestaTipo(3, 999)).isEmpty();
    }

    @Test
    void skipsEnrichmentWhenPropuestaIsNullAndEmptyTipoShortCircuits() {
        var entity = PropuestaOfertaGuaraniEntity.builder().propuesta(28).ubicacion(3).build();
        var domain = PropuestaOfertaGuarani.builder().build();
        when(repository.findAllByUbicacion(3)).thenReturn(List.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        assertThat(adapter.findAllByUbicacion(3).getFirst().getPropuestaRel()).isNull();
        verifyNoInteractions(findPropuestaGuaraniUseCase);
    }
}

package um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaContactoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaDocumentoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaRequisitoPresentadoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaRequisitoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaRequisitoTipoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.model.PersonaTipoDocumentoResumen;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.persona.domain.ports.in.FindPersonaGuaraniUseCase;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.domain.model.PropuestaAspiraGuarani;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.infrastructure.persistence.entity.PropuestaAspiraGuaraniEntity;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.infrastructure.persistence.mapper.PropuestaAspiraGuaraniMapper;
import um.tesoreria.guarani.hexagonal.guarani.propuestas.propuestaAspira.infrastructure.persistence.repository.JpaPropuestaAspiraGuaraniRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaPropuestaAspiraGuaraniRepositoryAdapterTest {

    private static final Integer PROPUESTA = 12;
    private static final Integer UBICACION = 3;
    private static final LocalDate FECHA_DESDE = LocalDate.of(2026, 3, 1);

    @Mock
    private JpaPropuestaAspiraGuaraniRepository jpaPropuestaAspiraGuaraniRepository;

    @Mock
    private PropuestaAspiraGuaraniMapper mapper;

    @Mock
    private FindPersonaGuaraniUseCase findPersonaGuaraniUseCase;

    @InjectMocks
    private JpaPropuestaAspiraGuaraniRepositoryAdapter adapter;

    @Test
    void convertsAnioAcademicoToBigDecimalAndMapsResults() {
        PropuestaAspiraGuaraniEntity entity = PropuestaAspiraGuaraniEntity.builder()
                .propuestaAspira(1)
                .anioAcademico(new BigDecimal("2026.00"))
                .build();
        PropuestaAspiraGuarani domain = PropuestaAspiraGuarani.builder().propuestaAspira(1).build();
        when(jpaPropuestaAspiraGuaraniRepository
                .findAllByPropuestaAndUbicacionAndFechaInscripcionGreaterThanEqualAndAnioAcademico(
                        eq(PROPUESTA), eq(UBICACION), eq(FECHA_DESDE), any(BigDecimal.class)))
                .thenReturn(List.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);

        List<PropuestaAspiraGuarani> result = adapter.findAllByPropuestaAndUbicacionAndFechaInscripcionFromAndAnioAcademico(
                PROPUESTA, UBICACION, FECHA_DESDE, 2026);

        ArgumentCaptor<BigDecimal> captor = ArgumentCaptor.forClass(BigDecimal.class);
        verify(jpaPropuestaAspiraGuaraniRepository)
                .findAllByPropuestaAndUbicacionAndFechaInscripcionGreaterThanEqualAndAnioAcademico(
                        eq(PROPUESTA), eq(UBICACION), eq(FECHA_DESDE), captor.capture());
        assertThat(captor.getValue()).isEqualByComparingTo("2026");
        assertThat(result).containsExactly(domain);
    }

    @Test
    void propagatesNullAnioAcademicoWithoutFailing() {
        when(jpaPropuestaAspiraGuaraniRepository
                .findAllByPropuestaAndUbicacionAndFechaInscripcionGreaterThanEqualAndAnioAcademico(
                        eq(PROPUESTA), eq(UBICACION), eq(FECHA_DESDE), isNull()))
                .thenReturn(List.of());

        assertThat(adapter.findAllByPropuestaAndUbicacionAndFechaInscripcionFromAndAnioAcademico(
                PROPUESTA, UBICACION, FECHA_DESDE, null)).isEmpty();
    }

    @Test
    void enrichesThePersonaWithDocumentoContactosYRequisitos() {
        var entity = PropuestaAspiraGuaraniEntity.builder().propuestaAspira(1).build();
        var domain = PropuestaAspiraGuarani.builder().propuestaAspira(1).persona(4500).build();
        when(jpaPropuestaAspiraGuaraniRepository.findById(1)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(findPersonaGuaraniUseCase.findByPersonaId(4500)).thenReturn(Optional.of(PersonaGuarani.builder()
                .persona(4500).apellido("Perez").nombres("Ana").documentoPrincipal(10)
                .documentoPrincipalRel(PersonaDocumentoResumen.builder().documento(10).persona(4500)
                        .nroDocumento("48396723")
                        .tipoDocumentoRel(PersonaTipoDocumentoResumen.builder().tipoDocumento((short) 1)
                                .descripcion("DNI").build())
                        .build())
                .contactos(List.of(PersonaContactoResumen.builder().personaContacto(1).persona(4500)
                        .email("a@b.com").build()))
                .requisitosPresentados(List.of(PersonaRequisitoPresentadoResumen.builder()
                        .requisitoPresentado(2).persona(4500).requisito(10)
                        .requisitoRel(PersonaRequisitoResumen.builder().requisito(10).nombre("Titulo")
                                .requisitoTipo(4).requisitoTipoRel(PersonaRequisitoTipoResumen.builder()
                                        .requisitoTipo(4).nombre("Secundario").publico("S").icono("id").build())
                                .build())
                        .build()))
                .build()));

        var result = adapter.findByPropuestaAspiraId(1).orElseThrow();

        assertThat(result.getPersonaRel()).isNotNull();
        assertThat(result.getPersonaRel().getApellido()).isEqualTo("Perez");
        assertThat(result.getPersonaRel().getDocumentoPrincipalRel().getNroDocumento()).isEqualTo("48396723");
        assertThat(result.getPersonaRel().getDocumentoPrincipalRel().getTipoDocumentoRel().getDescripcion()).isEqualTo("DNI");
        assertThat(result.getPersonaRel().getContactos()).singleElement()
                .satisfies(c -> assertThat(c.getEmail()).isEqualTo("a@b.com"));
        assertThat(result.getPersonaRel().getRequisitosPresentados()).singleElement().satisfies(r -> {
            assertThat(r.getRequisitoRel().getNombre()).isEqualTo("Titulo");
            assertThat(r.getRequisitoRel().getRequisitoTipoRel().getNombre()).isEqualTo("Secundario");
        });
    }

    @Test
    void keepsPersonaRelNullWhenThePersonaDoesNotExist() {
        var entity = PropuestaAspiraGuaraniEntity.builder().propuestaAspira(2).build();
        var domain = PropuestaAspiraGuarani.builder().propuestaAspira(2).persona(999).build();
        when(jpaPropuestaAspiraGuaraniRepository.findById(2)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(findPersonaGuaraniUseCase.findByPersonaId(999)).thenReturn(Optional.empty());

        assertThat(adapter.findByPropuestaAspiraId(2).orElseThrow().getPersonaRel()).isNull();
    }
}

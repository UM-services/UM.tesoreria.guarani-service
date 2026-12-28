package um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.client.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.AlumnoPropuesta;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.CreatePersonalesResult;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.DomicilioCore;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.domain.model.PersonaCore;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.client.dto.CreatePersonalesResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.client.dto.DomicilioCoreResponse;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.alumno.infrastructure.client.dto.PersonaCoreResponse;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class CreatePersonalesResponseMapperTest {

    private final CreatePersonalesResponseMapper mapper = new CreatePersonalesResponseMapper();

    @Test
    void mapsAllNestedFieldsInBothDirections() {
        var alumno = AlumnoGuarani.builder().alumno(1).persona(4500).propuesta(3).build();
        var propuesta = AlumnoPropuesta.builder().propuesta(3).nombre("Licenciatura").build();
        var domain = CreatePersonalesResult.builder()
                .result(true)
                .alumnoGuarani(alumno)
                .propuestaGuarani(propuesta)
                .persona(PersonaCore.builder().uniqueId(99L).personaId(new BigDecimal("1234567"))
                        .documentoId(1).apellido("Perez").nombre("Ana").numeroPrefijo("AA").numeroPosfijo("")
                        .guaraniPersona(4500L).build())
                .domicilio(DomicilioCore.builder().domicilioId(7L).personaId(new BigDecimal("1234567"))
                        .documentoId(1).fecha(OffsetDateTime.parse("2026-01-01T10:00:00-03:00"))
                        .calle("Calle").puerta("123").localidadId(55).emailPersonal("a@b.com").build())
                .build();

        var response = mapper.toResponse(domain);

        assertThat(response.getResult()).isTrue();
        assertThat(response.getAlumnoGuarani().getAlumno()).isEqualTo(1);
        assertThat(response.getPropuestaGuarani().getPropuesta()).isEqualTo(3);
        assertThat(response.getPersona().getUniqueId()).isEqualTo(99L);
        assertThat(response.getPersona().getNumeroPrefijo()).isEqualTo("AA");
        assertThat(response.getPersona().getGuaraniPersona()).isEqualTo(4500L);
        assertThat(response.getDomicilio().getDomicilioId()).isEqualTo(7L);
        assertThat(response.getDomicilio().getCalle()).isEqualTo("Calle");
        assertThat(response.getDomicilio().getEmailPersonal()).isEqualTo("a@b.com");

        var roundTrip = mapper.toDomain(response);

        assertThat(roundTrip.getResult()).isTrue();
        assertThat(roundTrip.getAlumnoGuarani().getAlumno()).isEqualTo(1);
        assertThat(roundTrip.getPropuestaGuarani().getPropuesta()).isEqualTo(3);
        assertThat(roundTrip.getPersona().getUniqueId()).isEqualTo(99L);
        assertThat(roundTrip.getDomicilio().getDomicilioId()).isEqualTo(7L);
        assertThat(roundTrip.getDomicilio().getCalle()).isEqualTo("Calle");
    }

    @Test
    void mapsNullsToNull() {
        assertThat(mapper.toDomain(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        var response = CreatePersonalesResponse.builder().result(false).build();
        var domain = mapper.toDomain(response);
        assertThat(domain.getResult()).isFalse();
        assertThat(domain.getPersona()).isNull();
        assertThat(domain.getDomicilio()).isNull();
        assertThat(mapper.toResponse(CreatePersonalesResult.builder().result(false).build()).getPersona()).isNull();
    }
}

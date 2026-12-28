package um.tesoreria.guarani.hexagonal.guarani.morosidad.infrastructure.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.application.exception.MorosidadAlumnoException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.application.service.MorosidadAlumnoService;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.model.MorosidadAlumnoEstado;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.domain.model.MorosidadDeuda;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.infrastructure.web.mapper.MorosidadAlumnoDtoMapper;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.application.exception.MorosidadConflictoException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class MorosidadAlumnoControllerTest {

    @Mock
    private MorosidadAlumnoService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new MorosidadAlumnoController(service, new MorosidadAlumnoDtoMapper()))
                .build();
    }

    @Test
    void aplicaMorosidadYDevuelveEstado() throws Exception {
        when(service.apply(eq(4353), eq(true), eq(70001), any()))
                .thenReturn(MorosidadAlumnoEstado.builder()
                        .alumno(4353).moroso(true).idMoroso(56160).fecha(LocalDate.of(2026, 12, 19))
                        .tiposDeuda(List.of(MorosidadDeuda.builder()
                                .tipoDeuda((short) 1).deuda(new BigDecimal("150.25")).build()))
                        .build());

        mockMvc.perform(put("/api/tesoreria/guarani/morosidad/4353")
                        .contentType("application/json")
                        .content("""
                                {"moroso":true,"nroTransaccion":70001,"deuda":150.25}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alumno").value(4353))
                .andExpect(jsonPath("$.moroso").value(true))
                .andExpect(jsonPath("$.idMoroso").value(56160))
                .andExpect(jsonPath("$.fecha").value("2026-12-19"))
                .andExpect(jsonPath("$.tiposDeuda[0].tipoDeuda").value(1))
                .andExpect(jsonPath("$.tiposDeuda[0].deuda").value(150.25));
    }

    @Test
    void validaBodyYErroresDeNegocio() throws Exception {
        mockMvc.perform(put("/api/tesoreria/guarani/morosidad/4353")
                        .contentType("application/json")
                        .content("""
                                {"nroTransaccion":70001,"deuda":150.25}
                                """))
                .andExpect(status().isBadRequest());

        when(service.apply(eq(4353), eq(true), eq(null), eq(null)))
                .thenThrow(new MorosidadAlumnoException("deuda es obligatorio cuando moroso=true"));
        mockMvc.perform(put("/api/tesoreria/guarani/morosidad/4353")
                        .contentType("application/json")
                        .content("""
                                {"moroso":true}
                                """))
                .andExpect(status().isBadRequest());

        when(service.apply(eq(4353), eq(true), eq(1), any()))
                .thenThrow(new MorosidadConflictoException("duplicado"));
        mockMvc.perform(put("/api/tesoreria/guarani/morosidad/4353")
                        .contentType("application/json")
                        .content("""
                                {"moroso":true,"nroTransaccion":1,"deuda":1.00}
                                """))
                .andExpect(status().isConflict());
    }
}

package um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.exception.MorosoGuaraniConflictException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.exception.MorosoGuaraniException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.service.MorosoGuaraniService;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.domain.model.MorosoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.infrastructure.web.mapper.MorosoGuaraniDtoMapper;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class MorosoGuaraniControllerTest {

    @Mock
    private MorosoGuaraniService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new MorosoGuaraniController(service, new MorosoGuaraniDtoMapper()))
                .build();
    }

    @Test
    void getAllYPorAlumnoDevuelvenJson() throws Exception {
        when(service.getAll()).thenReturn(List.of(moroso()));
        when(service.getByAlumno(4353)).thenReturn(List.of(moroso()));

        mockMvc.perform(get("/api/tesoreria/guarani/moroso/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idMoroso").value(56112))
                .andExpect(jsonPath("$[0].alumno").value(4353))
                .andExpect(jsonPath("$[0].nroTransaccion").value(56112))
                .andExpect(jsonPath("$[0].fecha").value("2026-12-17"));

        mockMvc.perform(get("/api/tesoreria/guarani/moroso/alumno/4353"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].alumno").value(4353));
    }

    @Test
    void getPorIdYTransaccionDevuelven404SiNoExiste() throws Exception {
        when(service.getById(999)).thenThrow(new MorosoGuaraniException(999));
        when(service.getByNroTransaccion(999)).thenThrow(new MorosoGuaraniException("missing"));

        mockMvc.perform(get("/api/tesoreria/guarani/moroso/999"))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/tesoreria/guarani/moroso/transaccion/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void creaMorosoDevuelve201YConflict409() throws Exception {
        when(service.create(any())).thenReturn(moroso());
        when(service.create(any())).thenReturn(moroso());

        mockMvc.perform(post("/api/tesoreria/guarani/moroso/")
                        .contentType("application/json")
                        .content("""
                                {"alumno":4353,"nroTransaccion":56112}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idMoroso").value(56112));

        when(service.create(any())).thenThrow(new MorosoGuaraniConflictException("duplicado"));
        mockMvc.perform(post("/api/tesoreria/guarani/moroso/")
                        .contentType("application/json")
                        .content("""
                                {"alumno":4353,"nroTransaccion":56112}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void validaBodyYActualizaYElimina() throws Exception {
        when(service.update(any(), any())).thenReturn(moroso());

        mockMvc.perform(post("/api/tesoreria/guarani/moroso/")
                        .contentType("application/json")
                        .content("""
                                {"alumno":null,"nroTransaccion":56112}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/tesoreria/guarani/moroso/56112")
                        .contentType("application/json")
                        .content("""
                                {"alumno":4353,"nroTransaccion":56112}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idMoroso").value(56112));

        mockMvc.perform(delete("/api/tesoreria/guarani/moroso/56112"))
                .andExpect(status().isNoContent());

        doThrow(new MorosoGuaraniException(999)).when(service).delete(999);
        mockMvc.perform(delete("/api/tesoreria/guarani/moroso/999"))
                .andExpect(status().isNotFound());
    }

    private MorosoGuarani moroso() {
        return MorosoGuarani.builder()
                .idMoroso(56112).alumno(4353).nroTransaccion(56112)
                .fecha(LocalDate.of(2026, 12, 17)).build();
    }
}

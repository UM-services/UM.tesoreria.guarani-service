package um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.exception.MorosoExtGuaraniConflictException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.exception.MorosoExtGuaraniException;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.service.MorosoExtGuaraniService;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.domain.model.MorosoExtGuarani;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.infrastructure.web.mapper.MorosoExtGuaraniDtoMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class MorosoExtGuaraniControllerTest {

    @Mock
    private MorosoExtGuaraniService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new MorosoExtGuaraniController(service, new MorosoExtGuaraniDtoMapper()))
                .build();
    }

    @Test
    void getAllYPorMorosoDevuelvenJson() throws Exception {
        when(service.getAll()).thenReturn(List.of(morosoExt()));
        when(service.getByIdMoroso(56112)).thenReturn(List.of(morosoExt()));

        mockMvc.perform(get("/api/tesoreria/guarani/morosoExt/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idMorosoExt").value(56112))
                .andExpect(jsonPath("$[0].tipoDeuda").value(2))
                .andExpect(jsonPath("$[0].deuda").value(1.0));

        mockMvc.perform(get("/api/tesoreria/guarani/morosoExt/moroso/56112"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idMorosoExt").value(56112));
    }

    @Test
    void getPorClaveCompuestaDevuelveOkY404() throws Exception {
        when(service.getById(56112, (short) 2)).thenReturn(morosoExt());
        when(service.getById(999, (short) 2)).thenThrow(new MorosoExtGuaraniException(999, (short) 2));

        mockMvc.perform(get("/api/tesoreria/guarani/morosoExt/56112/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipoDeuda").value(2));
        mockMvc.perform(get("/api/tesoreria/guarani/morosoExt/999/2"))
                .andExpect(status().isNotFound());
    }

    @Test
    void creaMorosoExtDevuelve201YConflict409() throws Exception {
        when(service.create(any())).thenReturn(morosoExt());

        mockMvc.perform(post("/api/tesoreria/guarani/morosoExt/")
                        .contentType("application/json")
                        .content("""
                                {"idMorosoExt":56112,"tipoDeuda":2,"deuda":1.00}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idMorosoExt").value(56112))
                .andExpect(jsonPath("$.tipoDeuda").value(2));

        when(service.create(any())).thenThrow(new MorosoExtGuaraniConflictException(56112, (short) 2));
        mockMvc.perform(post("/api/tesoreria/guarani/morosoExt/")
                        .contentType("application/json")
                        .content("""
                                {"idMorosoExt":56112,"tipoDeuda":2,"deuda":1.00}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void actualizaYEliminaDevuelve204Y404() throws Exception {
        when(service.update(eq(56112), eq((short) 2), any())).thenReturn(morosoExt());

        mockMvc.perform(put("/api/tesoreria/guarani/morosoExt/56112/2")
                        .contentType("application/json")
                        .content("""
                                {"deuda":1.00}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deuda").value(1.0));

        mockMvc.perform(delete("/api/tesoreria/guarani/morosoExt/56112/2"))
                .andExpect(status().isNoContent());

        doThrow(new MorosoExtGuaraniException(999, (short) 2))
                .when(service).delete(999, (short) 2);
        mockMvc.perform(delete("/api/tesoreria/guarani/morosoExt/999/2"))
                .andExpect(status().isNotFound());
    }

    private MorosoExtGuarani morosoExt() {
        return MorosoExtGuarani.builder()
                .idMorosoExt(56112).tipoDeuda((short) 2).deuda(new BigDecimal("1.00")).build();
    }
}

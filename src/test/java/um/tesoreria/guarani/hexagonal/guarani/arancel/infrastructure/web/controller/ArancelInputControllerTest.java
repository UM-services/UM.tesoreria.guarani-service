package um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import um.tesoreria.guarani.hexagonal.guarani.arancel.application.service.ArancelInputService;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelInputResultado;
import um.tesoreria.guarani.hexagonal.guarani.arancel.domain.model.ArancelMateriaResultado;
import um.tesoreria.guarani.hexagonal.guarani.arancel.infrastructure.web.mapper.ArancelInputDtoMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ArancelInputControllerTest {

    @Mock
    private ArancelInputService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ArancelInputController(service, new ArancelInputDtoMapper())).build();
    }

    @Test
    void devuelveElSnapshotDeSoloLectura() throws Exception {
        when(service.getInput(any())).thenReturn(ArancelInputResultado.builder()
                .alumno(1).persona(205530).documento("48396723").planVersion(215).anioAcademico(2027)
                .materias(List.of(ArancelMateriaResultado.builder()
                        .materiaId("ADM-I").nombre("ADMINISTRACIÓN I").anioPlan(1)
                        .periodo("PRIMER_SEMESTRE").build()))
                .planMaterias(List.of())
                .advertencias(List.of())
                .build());

        mockMvc.perform(post("/api/tesoreria/guarani/arancel/input")
                        .contentType("application/json")
                        .content("""
                                {"documento":"48396723","anioAcademico":2027,"responsableAcademicaId":8,"ubicacionId":1,"planVersion":215}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alumno").value(1))
                .andExpect(jsonPath("$.materias[0].periodo").value("PRIMER_SEMESTRE"));
    }
}

package um.tesoreria.guarani.hexagonal.guarani.matriculados.infrastructure.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.application.service.MatriculadosService;
import um.tesoreria.guarani.configuration.security.GuaraniScopeService;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.*;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.infrastructure.web.mapper.MatriculadosDtoMapper;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class MatriculadosControllerTest {

    @Mock
    private MatriculadosService service;

    @Mock
    private GuaraniScopeService scopeService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .subject("80")
                .claim("sub", "80")
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
        mockMvc = MockMvcBuilders
                .standaloneSetup(new MatriculadosController(service, new MatriculadosDtoMapper(), scopeService))
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @Test
    void searchDevuelveEstadoCarreraYMateriasConPeriodo() throws Exception {
        when(scopeService.puede(any(), any(), any())).thenReturn(true);
        when(service.getMatriculados(any())).thenReturn(resultado());

        mockMvc.perform(post("/api/tesoreria/guarani/matriculados/search")
                        .contentType("application/json")
                        .content("""
                                {"responsableAcademicaId":8,"ubicacionId":1,"anioAcademico":2027,"propuestaTipo":200}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.conMaterias").value(1))
                .andExpect(jsonPath("$.alumnos[0].persona").value(205530))
                .andExpect(jsonPath("$.alumnos[0].estado").value("MATRICULADO"))
                .andExpect(jsonPath("$.alumnos[0].fechaInscripcion").value("2026-12-11"))
                .andExpect(jsonPath("$.alumnos[0].propuestaNombre").value("Licenciado en Administración de Negocios"))
                .andExpect(jsonPath("$.alumnos[0].materias[0].periodoNombre").value("Semestre 1"))
                .andExpect(jsonPath("$.alumnos[0].materias[0].anioPlan").value(1))
                .andExpect(jsonPath("$.alumnos[0].materias[0].fechaInscripcion").value("2026-02-10"));
    }

    @Test
    void lectivosDevuelveLosAniosDisponibles() throws Exception {
        when(service.getAniosLectivos()).thenReturn(List.of(2027, 2026));

        mockMvc.perform(get("/api/tesoreria/guarani/matriculados/lectivos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].anioAcademico").value(2027))
                .andExpect(jsonPath("$[0].nombre").value("2027"))
                .andExpect(jsonPath("$[1].anioAcademico").value(2026));
    }

    private MatriculadosResultado resultado() {
        var materia = MateriaMatriculada.builder()
                .alumno(49945).materia("ADMINISTRACIÓN I").codigo("06022019-101")
                .comision("MZ-A-06022019-101").periodo(PeriodoMateria.PRIMER_SEMESTRE)
                .periodoNombre("Semestre 1").periodoLectivo(65).periodoLectivoNombre("Lectivo 2027- FCE")
                .anioPlan(1).anioCursada((short) 1).estado("A")
                .fechaInscripcion(LocalDate.of(2026, 2, 10)).build();
        var alumno = Matriculado.builder()
                .persona(205530).documento("48396723").tipoDocumento("DNI")
                .apellido("HORMILLA FLORES").nombres("Armando Isaac").alumno(49945)
                .propuesta(28).propuestaNombre("Licenciado en Administración de Negocios")
                .propuestaTipo(200).propuestaTipoNombre("Grado")
                .plan(16).planVersion(215).planNombre("2019").planVersionNombre("V1.2")
                .ubicacion(1).sede("Mendoza").calidad("A").situacionAsp(1)
                .fechaInscripcion(LocalDate.of(2026, 12, 11)).estado(EstadoMatriculado.MATRICULADO)
                .cantidadMaterias(1).materias(List.of(materia)).build();
        return MatriculadosResultado.builder()
                .responsableAcademicaId(8).responsableAcademicaNombre("Facultad de Ciencias Económicas")
                .ubicacionId(1).ubicacionNombre("Mendoza").anioAcademico(2027)
                .alumnos(List.of(alumno)).build();
    }
}

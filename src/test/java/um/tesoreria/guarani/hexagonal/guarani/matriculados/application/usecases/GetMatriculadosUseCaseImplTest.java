package um.tesoreria.guarani.hexagonal.guarani.matriculados.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.application.exception.MatriculadosException;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.*;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.ports.out.MatriculadosDataPort;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GetMatriculadosUseCaseImplTest {

    @Test
    void armaMatriculadosConEstadoCarreraYPeriodoDeMaterias() {
        var port = new FakePort();
        var useCase = new GetMatriculadosUseCaseImpl(port);

        var resultado = useCase.getMatriculados(MatriculadosFiltro.builder()
                .responsableAcademicaId(8)
                .ubicacionId(1)
                .anioAcademico(2027)
                .incluirPasivos(false)
                .build());

        assertEquals(8, resultado.getResponsableAcademicaId());
        assertEquals("Facultad de Ciencias Económicas", resultado.getResponsableAcademicaNombre());
        assertEquals("Mendoza", resultado.getUbicacionNombre());
        assertEquals(2, resultado.getAlumnos().size());

        var armando = resultado.getAlumnos().stream()
                .filter(a -> Integer.valueOf(205530).equals(a.getPersona()))
                .findFirst()
                .orElseThrow();
        assertEquals(EstadoMatriculado.MATRICULADO, armando.getEstado());
        assertEquals("Licenciado en Administración de Negocios", armando.getPropuestaNombre());
        assertEquals("2019", armando.getPlanNombre());
        assertEquals("V1.2", armando.getPlanVersionNombre());
        assertEquals(7, armando.getCantidadMaterias());
        assertEquals(4, armando.getMaterias().stream()
                .filter(m -> m.getPeriodo() == PeriodoMateria.PRIMER_SEMESTRE).count());
        assertEquals(3, armando.getMaterias().stream()
                .filter(m -> m.getPeriodo() == PeriodoMateria.SEGUNDO_SEMESTRE).count());

        var sinMaterias = resultado.getAlumnos().stream()
                .filter(a -> Integer.valueOf(205531).equals(a.getPersona()))
                .findFirst()
                .orElseThrow();
        assertEquals(EstadoMatriculado.MATRICULADO_SIN_MATERIAS, sinMaterias.getEstado());
        assertEquals(0, sinMaterias.getCantidadMaterias());
    }

    @Test
    void excluyeRechazados() {
        var resultado = new GetMatriculadosUseCaseImpl(new FakePort()).getMatriculados(
                MatriculadosFiltro.builder()
                        .responsableAcademicaId(8)
                        .ubicacionId(1)
                        .anioAcademico(2027)
                        .build());

        assertTrue(resultado.getAlumnos().stream()
                .noneMatch(a -> Integer.valueOf(205532).equals(a.getPersona())));
    }

    @Test
    void exigeFacultadSedeYCiclo() {
        var useCase = new GetMatriculadosUseCaseImpl(new FakePort());
        assertThrows(MatriculadosException.class, () -> useCase.getMatriculados(null));
        assertThrows(MatriculadosException.class, () -> useCase.getMatriculados(
                MatriculadosFiltro.builder().responsableAcademicaId(8).build()));
    }

    private static final class FakePort implements MatriculadosDataPort {

        private static final int PLAN_VERSION = 215;

        @Override
        public List<CarreraMatriculada> findCarreras(
                Integer responsableAcademicaId, Integer propuestaTipo, Integer propuesta) {
            return List.of(
                    CarreraMatriculada.builder().propuesta(28)
                            .nombre("Licenciado en Administración de Negocios")
                            .propuestaTipo(200).propuestaTipoNombre("Grado").build(),
                    CarreraMatriculada.builder().propuesta(27)
                            .nombre("Contador Público")
                            .propuestaTipo(200).propuestaTipoNombre("Grado").build());
        }

        @Override
        public List<AspiranteMatriculado> findAspirantes(Integer anioAcademico, Collection<Integer> propuestas) {
            return List.of(
                    AspiranteMatriculado.builder().persona(205530).propuesta(28).situacionAsp(1)
                            .fechaInscripcion(LocalDate.of(2026, 12, 11)).build(),
                    AspiranteMatriculado.builder().persona(205531).propuesta(28).situacionAsp(2)
                            .fechaInscripcion(LocalDate.of(2026, 12, 10)).build(),
                    AspiranteMatriculado.builder().persona(205532).propuesta(28).situacionAsp(5)
                            .fechaInscripcion(LocalDate.of(2026, 12, 9)).build());
        }

        @Override
        public List<AlumnoMatriculado> findAlumnos(
                Collection<Integer> propuestas, Integer ubicacionId, boolean incluirPasivos) {
            return List.of(
                    alumno(49945, 205530, "HORMILLA FLORES", "Armando Isaac", "48396723", "A"),
                    alumno(49946, 205531, "PEREZ", "Ana", "30000001", "A"),
                    alumno(49947, 205532, "RECHAZADO", "Test", "30000002", "P"));
        }

        @Override
        public List<MateriaMatriculada> findMaterias(Collection<Integer> alumnos, Integer anioAcademico) {
            return List.of(
                    materia(49945, "ADMINISTRACIÓN I", "06022019-101", PeriodoMateria.PRIMER_SEMESTRE),
                    materia(49945, "DERECHO PÚBLICO ARGENTINO Y DE LA INTEGRACIÓN", "06022019-102", PeriodoMateria.PRIMER_SEMESTRE),
                    materia(49945, "INTRODUCCIÓN A LA CONTABILIDAD", "06022019-105", PeriodoMateria.PRIMER_SEMESTRE),
                    materia(49945, "MATEMÁTICA I", "06022019-106", PeriodoMateria.PRIMER_SEMESTRE),
                    materia(49945, "ECONOMÍA", "06022019-103", PeriodoMateria.SEGUNDO_SEMESTRE),
                    materia(49945, "INFORMÁTICA APLICADA", "06022019-104", PeriodoMateria.SEGUNDO_SEMESTRE),
                    materia(49945, "MATEMÁTICA II", "06022019-107", PeriodoMateria.SEGUNDO_SEMESTRE),
                    materia(49947, "MATERIA RECHAZADO", "06022019-999", PeriodoMateria.PRIMER_SEMESTRE));
        }

        @Override
        public Map<Integer, PlanEstudio> findPlanes(Collection<Integer> planVersions) {
            return Map.of(PLAN_VERSION, PlanEstudio.builder().plan(16).planVersion(PLAN_VERSION)
                    .propuesta(28).planNombre("2019").versionNombre("V1.2").build());
        }

        @Override
        public List<Integer> findAniosLectivos() {
            return List.of(2027, 2026);
        }

        @Override
        public String findResponsableAcademicaNombre(Integer responsableAcademicaId) {
            return "Facultad de Ciencias Económicas";
        }

        @Override
        public String findUbicacionNombre(Integer ubicacionId) {
            return "Mendoza";
        }

        private AlumnoMatriculado alumno(Integer alumno, Integer persona, String apellido, String nombres,
                                         String documento, String calidad) {
            return AlumnoMatriculado.builder().alumno(alumno).persona(persona).propuesta(28)
                    .planVersion(PLAN_VERSION).ubicacion(1).calidad(calidad).apellido(apellido)
                    .nombres(nombres).documento(documento).tipoDocumento("DNI").build();
        }

        private MateriaMatriculada materia(Integer alumno, String nombre, String codigo, PeriodoMateria periodo) {
            return MateriaMatriculada.builder().alumno(alumno).materia(nombre).codigo(codigo)
                    .comision("MZ-A-" + codigo).periodo(periodo)
                    .periodoNombre(periodo == PeriodoMateria.PRIMER_SEMESTRE ? "Semestre 1" : "Semestre 2")
                    .periodoLectivo(65).periodoLectivoNombre("Lectivo 2027- FCE")
                    .anioPlan(1).anioCursada((short) 1).estado("A").build();
        }
    }
}

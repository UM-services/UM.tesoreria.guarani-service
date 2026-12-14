package um.tesoreria.guarani.hexagonal.guarani.matriculados;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.application.service.MatriculadosService;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.EstadoMatriculado;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.MatriculadosFiltro;
import um.tesoreria.guarani.hexagonal.guarani.matriculados.domain.model.PeriodoMateria;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Prueba de lectura contra el Postgres de desarrollo de Guaraní. Solo lectura y opt-in.
 *
 * <p>Corrida: {@code GUARANI_DEV_IT=true ./mvnw -Dtest=MatriculadoPostgresDevIT test}, con
 * {@code APP_SERVER}, {@code APP_DATABASE}, {@code APP_USERNAME} y {@code APP_PASSWORD} en el entorno.
 * No corre en CI: surefire solo toma {@code *Test}.
 *
 * <p>Los mensajes de aserción no incluyen documentos ni nombres.
 */
@SpringBootTest(properties = {
        "app.testing=true",
        "spring.datasource.hikari.read-only=true",
        "spring.cloud.consul.enabled=false",
        "spring.cloud.discovery.enabled=false",
        "tesoreria.audit.mode=OFF"
})
@EnabledIfEnvironmentVariable(named = "GUARANI_DEV_IT", matches = "true")
@Transactional(readOnly = true)
class MatriculadoPostgresDevIT {

    private static final int FCE = 8;
    private static final int FCJS = 6;
    private static final int FCS = 7;
    private static final int MENDOZA = 1;
    private static final int ANIO = 2027;
    private static final int GRADO = 200;

    @Autowired
    private MatriculadosService service;

    @Test
    void fce2027DevuelveLos18AlumnosConSieteMaterias() {
        var resultado = service.getMatriculados(filtro(FCE));
        assertThat(resultado.getAlumnos()).hasSize(18);
        assertThat(resultado.getAlumnos()).allSatisfy(alumno -> {
            assertThat(alumno.getCantidadMaterias()).isEqualTo(7);
            assertThat(alumno.getMaterias().stream()
                    .filter(materia -> materia.getPeriodo() == PeriodoMateria.PRIMER_SEMESTRE).count()).isEqualTo(4);
            assertThat(alumno.getMaterias().stream()
                    .filter(materia -> materia.getPeriodo() == PeriodoMateria.SEGUNDO_SEMESTRE).count()).isEqualTo(3);
        });
    }

    @Test
    void persona205530EsLicenciaturaEnAdministracionConSieteMaterias() {
        var armando = service.getMatriculados(filtro(FCE)).getAlumnos().stream()
                .filter(alumno -> Integer.valueOf(205530).equals(alumno.getPersona()))
                .findFirst()
                .orElseThrow();
        assertThat(armando.getPropuesta()).isEqualTo(28);
        assertThat(armando.getPropuestaNombre()).isEqualTo("Licenciado en Administración de Negocios");
        assertThat(armando.getPlanNombre()).isEqualTo("2019");
        assertThat(armando.getPlanVersionNombre()).isEqualTo("V1.2");
        assertThat(armando.getEstado()).isEqualTo(EstadoMatriculado.MATRICULADO);
        assertThat(armando.getCantidadMaterias()).isEqualTo(7);
        assertThat(armando.getMaterias()).allSatisfy(materia -> assertThat(materia.getAnioPlan()).isEqualTo(1));
    }

    @Test
    void fcjsYFcs2027DevuelvenAlumnosSinMaterias() {
        assertThat(service.getMatriculados(filtro(FCJS)).getAlumnos()).hasSize(11)
                .allSatisfy(alumno -> assertThat(alumno.getCantidadMaterias()).isZero());
        assertThat(service.getMatriculados(filtro(FCS)).getAlumnos()).hasSize(1)
                .allSatisfy(alumno -> assertThat(alumno.getCantidadMaterias()).isZero());
    }

    @Test
    void sinDatosDevuelveListaVacia() {
        var filtro = MatriculadosFiltro.builder()
                .responsableAcademicaId(FCE)
                .ubicacionId(MENDOZA)
                .anioAcademico(ANIO)
                .propuestaTipo(GRADO)
                .propuesta(999999)
                .incluirPasivos(false)
                .build();
        assertThat(service.getMatriculados(filtro).getAlumnos()).isEmpty();
    }

    private MatriculadosFiltro filtro(int responsableAcademicaId) {
        return MatriculadosFiltro.builder()
                .responsableAcademicaId(responsableAcademicaId)
                .ubicacionId(MENDOZA)
                .anioAcademico(ANIO)
                .propuestaTipo(GRADO)
                .incluirPasivos(false)
                .build();
    }
}

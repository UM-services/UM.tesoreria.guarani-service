package um.tesoreria.guarani.hexagonal.guarani.morosidad;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.moroso.application.service.MorosoGuaraniService;
import um.tesoreria.guarani.hexagonal.guarani.morosidad.morosoExt.application.service.MorosoExtGuaraniService;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Prueba de lectura y validación de mapeos contra el Postgres de desarrollo de Guaraní.
 *
 * <p>Corrida: {@code GUARANI_DEV_IT=true ./mvnw -Dtest=MorosidadPostgresDevIT test}, con
 * {@code APP_SERVER}, {@code APP_DATABASE}, {@code APP_USERNAME} y {@code APP_PASSWORD} en el entorno.
 * No corre en CI: surefire solo toma {@code *Test}.</p>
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
class MorosidadPostgresDevIT {

    @Autowired
    private MorosoGuaraniService morosoService;

    @Autowired
    private MorosoExtGuaraniService morosoExtService;

    @Test
    void validaYLeeTablasRealesDeMorosidad() {
        var morosos = morosoService.getAll();
        assertThat(morosos).isNotEmpty();
        assertThat(morosos).allSatisfy(m -> {
            assertThat(m.getIdMoroso()).isNotNull();
            assertThat(m.getAlumno()).isNotNull();
            assertThat(m.getNroTransaccion()).isNotNull();
            assertThat(m.getFecha()).isNotNull();
        });
        var primero = morosos.getFirst();
        assertThat(morosoService.getById(primero.getIdMoroso()).getAlumno())
                .isEqualTo(primero.getAlumno());
        assertThat(morosoService.getByAlumno(primero.getAlumno()))
                .anyMatch(m -> m.getIdMoroso().equals(primero.getIdMoroso()));

        var extensiones = morosoExtService.getAll();
        assertThat(extensiones).isNotEmpty();
        assertThat(extensiones).allSatisfy(e -> {
            assertThat(e.getIdMorosoExt()).isNotNull();
            assertThat(e.getTipoDeuda()).isNotNull();
        });
        var ext = extensiones.getFirst();
        assertThat(morosoExtService.getById(ext.getIdMorosoExt(), ext.getTipoDeuda()).getIdMorosoExt())
                .isEqualTo(ext.getIdMorosoExt());
        assertThat(morosoExtService.getByIdMoroso(ext.getIdMorosoExt()))
                .anyMatch(e -> e.getTipoDeuda().equals(ext.getTipoDeuda()));
    }
}

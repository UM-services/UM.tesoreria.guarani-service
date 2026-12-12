package um.tesoreria.guarani.configuration.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Set;

/**
 * Alcance de datos del módulo Guaraní.
 *
 * <p>Con {@code guarani.alcance.global} no se acota nada. Sin esa clave, la
 * facultad solicitada debe coincidir con el claim {@code responsableAcademicaId}
 * y la sede solicitada debe pertenecer al {@code geograficaId} del usuario
 * (mapeo Guaraní ↔ Tesium en core).</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GuaraniScopeService {

    private final PermisosCacheService permisosCacheService;
    private final CoreCatalogsClient coreCatalogsClient;

    public boolean puede(Jwt jwt, Integer responsableAcademicaId, Integer ubicacionId) {
        if (jwt == null) {
            return false;
        }
        Set<String> permisos = permisosCacheService.getPermisos(
                Long.valueOf(jwt.getSubject()), jwt.getTokenValue());
        Integer responsablePermitido = numero(jwt.getClaim("responsableAcademicaId"));
        Integer geograficaId = numero(jwt.getClaim("geograficaId"));
        log.debug("Guarani scope: user={} global={} responsable={} requestedResponsable={} geografica={} requestedUbicacion={} ubicaciones={}",
                jwt.getSubject(), permisos.contains("guarani.alcance.global"), responsablePermitido,
                responsableAcademicaId, geograficaId, ubicacionId,
                coreCatalogsClient.getUbicaciones());
        if (permisos.contains("guarani.alcance.global")) {
            return true;
        }

        if (responsableAcademicaId != null
                && (responsablePermitido == null || !responsableAcademicaId.equals(responsablePermitido))) {
            return false;
        }

        if (ubicacionId != null) {
            if (geograficaId == null) {
                return false;
            }
            boolean pertenece = coreCatalogsClient.getUbicaciones().stream()
                    .anyMatch(ubicacion -> Objects.equals(ubicacion.ubicacion(), ubicacionId)
                            && Objects.equals(ubicacion.geograficaId(), geograficaId));
            if (!pertenece) {
                return false;
            }
        }
        return true;
    }

    private Integer numero(Object claim) {
        return claim instanceof Number number ? number.intValue() : null;
    }
}

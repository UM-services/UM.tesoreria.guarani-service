package um.tesoreria.guarani.configuration.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/** Evaluador de permisos para {@code @PreAuthorize}. */
@Component("permisoEvaluator")
@RequiredArgsConstructor
public class PermisoEvaluator {

    private final PermisosCacheService permisosCacheService;

    public boolean tiene(Authentication authentication, String clave) {
        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication) || clave == null) {
            return false;
        }
        try {
            Long userId = Long.valueOf(jwtAuthentication.getToken().getSubject());
            return permisosCacheService
                    .getPermisos(userId, jwtAuthentication.getToken().getTokenValue())
                    .contains(clave);
        } catch (RuntimeException e) {
            return false;
        }
    }
}

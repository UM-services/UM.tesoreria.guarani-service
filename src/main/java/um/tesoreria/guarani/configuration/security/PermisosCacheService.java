package um.tesoreria.guarani.configuration.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.Set;

/**
 * Resuelve y cachea los permisos efectivos del usuario contra core.
 *
 * <p>El JWT sólo trae identidad y roles; los permisos se piden a
 * {@code /permisoEfectivo} y se cachean 2 minutos. Si core no responde, el
 * llamador deniega (fail-closed).</p>
 */
@Service
public class PermisosCacheService {

    private final RestClient restClient;
    private final Cache<Long, Set<String>> cache;

    public PermisosCacheService(
            @Value("${app.core.base-url:http://tesoreria-core-service:8092/api/tesoreria/core}")
            String coreBaseUrl) {
        this.restClient = RestClient.builder().baseUrl(coreBaseUrl).build();
        this.cache = Caffeine.newBuilder()
                .expireAfterWrite(Duration.ofMinutes(2))
                .maximumSize(10_000)
                .build();
    }

    public Set<String> getPermisos(Long userId, String token) {
        if (userId == null) {
            throw new AccessDeniedException("El JWT no contiene userId");
        }
        return cache.get(userId, id -> fetch(id, token));
    }

    private Set<String> fetch(Long userId, String token) {
        try {
            PermisoEfectivoResponse response = restClient.get()
                    .uri("/permisoEfectivo/usuario/{userId}", userId)
                    .headers(headers -> {
                        if (token != null && !token.isBlank()) {
                            headers.setBearerAuth(token);
                        }
                    })
                    .retrieve()
                    .body(PermisoEfectivoResponse.class);
            if (response == null || response.permisos() == null) {
                return Set.of();
            }
            return Set.copyOf(response.permisos());
        } catch (RuntimeException e) {
            throw new AccessDeniedException("No se pudieron resolver los permisos del usuario", e);
        }
    }
}

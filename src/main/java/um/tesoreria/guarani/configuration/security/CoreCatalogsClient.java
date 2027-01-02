package um.tesoreria.guarani.configuration.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Duration;
import java.util.List;

/**
 * Catálogo de asociaciones Guaraní ↔ Tesium que vive en core.
 * Se usa para validar el alcance por sede (el id de `sga_ubicaciones` no es el
 * mismo que el `geograficaId` de core).
 */
@Service
public class CoreCatalogsClient {

    private final RestClient restClient;
    private final ServiceTokenClient serviceTokenClient;
    private final Cache<String, List<GuaraniUbicacionResponse>> cache;

    public CoreCatalogsClient(
            @Value("${app.core.base-url:http://tesoreria-core-service:8092/api/tesoreria/core}")
            String coreBaseUrl,
            ServiceTokenClient serviceTokenClient) {
        this.restClient = RestClient.builder().baseUrl(coreBaseUrl).build();
        this.serviceTokenClient = serviceTokenClient;
        this.cache = Caffeine.newBuilder()
                .expireAfterWrite(Duration.ofMinutes(10))
                .maximumSize(1)
                .build();
    }

    public List<GuaraniUbicacionResponse> getUbicaciones() {
        return cache.get("ubicaciones", key -> {
            try {
                String authorization = currentAuthorization();
                var spec = restClient.get().uri("/guaraniUbicacion");
                if (authorization != null) {
                    spec = spec.header(HttpHeaders.AUTHORIZATION, authorization);
                }
                GuaraniUbicacionResponse[] response = spec
                        .retrieve()
                        .body(GuaraniUbicacionResponse[].class);
                return response == null ? List.of() : List.of(response);
            } catch (RuntimeException e) {
                return List.of();
            }
        });
    }

    private String currentAuthorization() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletAttributes) {
            String authorization = servletAttributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
            if (authorization != null && !authorization.isBlank()) {
                return authorization;
            }
        }
        String token = serviceTokenClient.tokenFor("tesoreria-core-service");
        return token == null ? null : "Bearer " + token;
    }

    public record GuaraniUbicacionResponse(Integer guaraniUbicacionId, Integer ubicacion,
                                           Integer geograficaId) {
    }
}

package um.tesoreria.guarani.configuration.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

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
    private final Cache<String, List<GuaraniUbicacionResponse>> cache;

    public CoreCatalogsClient(
            @Value("${app.core.base-url:http://tesoreria-core-service:8092/api/tesoreria/core}")
            String coreBaseUrl) {
        this.restClient = RestClient.builder().baseUrl(coreBaseUrl).build();
        this.cache = Caffeine.newBuilder()
                .expireAfterWrite(Duration.ofMinutes(10))
                .maximumSize(1)
                .build();
    }

    public List<GuaraniUbicacionResponse> getUbicaciones() {
        return cache.get("ubicaciones", key -> {
            try {
                GuaraniUbicacionResponse[] response = restClient.get()
                        .uri("/guaraniUbicacion")
                        .retrieve()
                        .body(GuaraniUbicacionResponse[].class);
                return response == null ? List.of() : List.of(response);
            } catch (RuntimeException e) {
                return List.of();
            }
        });
    }

    public record GuaraniUbicacionResponse(Integer guaraniUbicacionId, Integer ubicacion,
                                           Integer geograficaId) {
    }
}

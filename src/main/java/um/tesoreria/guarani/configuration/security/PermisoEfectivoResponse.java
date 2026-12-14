package um.tesoreria.guarani.configuration.security;

import java.util.List;

/** Respuesta de {@code GET /permisoEfectivo/usuario/{userId}} de core. */
public record PermisoEfectivoResponse(Long userId, List<String> permisos) {
}

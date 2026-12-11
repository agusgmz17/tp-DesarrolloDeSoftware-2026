package grupo25.impltp.web;

import java.time.Instant;
import java.util.List;

/**
 * Formato único de error de la API. El frontend muestra {@code mensaje} tal cual al usuario
 * y, si vienen, lista los {@code detalles} (por ejemplo, errores de validación por campo).
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String mensaje,
        String path,
        List<String> detalles) {

    public static ApiError of(int status, String error, String mensaje, String path, List<String> detalles) {
        return new ApiError(Instant.now(), status, error, mensaje, path, detalles);
    }
}

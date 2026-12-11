package grupo25.impltp.excepciones;

import java.util.List;

/**
 * Error de validación con uno o más detalles por campo para mostrar al usuario (HTTP 400).
 */
public class ValidacionException extends RuntimeException {

    private final List<String> detalles;

    public ValidacionException(String mensaje, List<String> detalles) {
        super(mensaje);
        this.detalles = List.copyOf(detalles);
    }

    public List<String> getDetalles() {
        return detalles;
    }
}
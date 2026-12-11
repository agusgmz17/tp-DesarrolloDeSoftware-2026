package grupo25.impltp.excepciones;

import java.util.ArrayList;
import java.util.List;

/**
 * El archivo de importación (CU006) no se puede procesar: faltan columnas o hay filas inválidas.
 * Es una {@link IllegalArgumentException} (HTTP 400) que además lleva el detalle fila por fila,
 * que {@code GlobalExceptionHandler} vuelca en {@code ApiError.detalles}.
 */
public class ImportacionInvalidaException extends IllegalArgumentException {

    private static final int MAX_DETALLES = 50;

    private final List<String> detalles;

    public ImportacionInvalidaException(String mensaje, List<String> detalles) {
        super(mensaje);
        this.detalles = limitar(detalles);
    }

    /** Arma la excepción para un archivo con filas inválidas (no se importa nada). */
    public static ImportacionInvalidaException filasInvalidas(List<String> errores) {
        String mensaje = errores.size() == 1
                ? "El archivo tiene 1 fila con errores. No se importó ningún candidato."
                : "El archivo tiene " + errores.size() + " filas con errores. No se importó ningún candidato.";
        return new ImportacionInvalidaException(mensaje, errores);
    }

    public List<String> getDetalles() {
        return detalles;
    }

    private static List<String> limitar(List<String> errores) {
        if (errores.size() <= MAX_DETALLES) {
            return List.copyOf(errores);
        }
        List<String> recortada = new ArrayList<>(errores.subList(0, MAX_DETALLES));
        recortada.add("… y " + (errores.size() - MAX_DETALLES) + " errores más.");
        return List.copyOf(recortada);
    }
}

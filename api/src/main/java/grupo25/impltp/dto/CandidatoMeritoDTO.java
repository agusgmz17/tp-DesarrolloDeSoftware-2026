package grupo25.impltp.dto;

import java.time.Instant;
import java.util.List;

/**
 * Un candidato en el reporte de orden de mérito (CU028).
 *
 * <p>{@code puntajeObtenido} solo se informa si el cuestionario está COMPLETO. Los "datos adicionales"
 * dependen del estado: completo → inicio, fin y accesos; incompleto → inicio, último cambio de estado
 * y accesos. Se envían todos y la pantalla muestra los que corresponden.</p>
 */
public record CandidatoMeritoDTO(
        String tipoDocumento,
        String nroDocumento,
        String apellido,
        String nombre,
        Double puntajeObtenido,
        String estadoCuestionario,
        Instant fechaInicio,
        Instant fechaFin,
        Instant fechaUltimoCambioEstado,
        Integer cantidadAccesos,
        List<String> competenciasNoAlcanzadas) {
}

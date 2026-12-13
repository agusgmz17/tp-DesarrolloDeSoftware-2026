package grupo25.impltp.dto;

/**
 * Resultado de dar de baja una pregunta (CU023, paso 3).
 *
 * @param nombre  nombre de la pregunta eliminada
 * @param mensaje cartel que debe mostrarse: "Los datos de la pregunta {nombre} han sido eliminados del sistema."
 */
public record BajaPreguntaDTO(String nombre, String mensaje) {
}

package grupo25.impltp.dto;

/**
 * Estadísticas de una importación de candidatos (CU006).
 *
 * @param creados      candidatos nuevos dados de alta
 * @param actualizados candidatos existentes cuyos datos se actualizaron
 * @param eliminados   candidatos activos que se dieron de baja (baja lógica)
 */
public record ResultadoImportacionDTO(int creados, int actualizados, int eliminados) {
}

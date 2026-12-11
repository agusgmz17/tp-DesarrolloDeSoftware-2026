package grupo25.impltp.dto;

/**
 * Resultado de guardar un bloque (CU026, pasos 7 y 8).
 *
 * @param finalizado {@code true} si era el último bloque y el cuestionario quedó COMPLETO
 * @param mensaje    cartel de éxito cuando finalizó; {@code null} si quedan bloques
 * @param siguiente  próximo bloque a responder; {@code null} cuando finalizó
 */
public record ResultadoBloqueDTO(boolean finalizado, String mensaje, CuestionarioDTO siguiente) {
}

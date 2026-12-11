package grupo25.impltp.dto;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

/**
 * Respuestas del bloque que el candidato acaba de completar (CU026, paso 5).
 *
 * @param numeroBloque número del bloque que se está enviando
 * @param respuestas   para cada pregunta (id), el ítem de respuesta elegido (id)
 */
public record RespuestasBloqueDTO(
        @NotNull(message = "El número de bloque es obligatorio")
        Integer numeroBloque,

        @NotNull(message = "Las respuestas son obligatorias")
        Map<Long, Long> respuestas) {
}

package grupo25.impltp.dto;

import java.time.Instant;

/** Evaluación de un puesto, para elegir sobre cuáles emitir el orden de mérito (CU028, paso 6). */
public record EvaluacionResumenDTO(
        Long id,
        Instant fechaCreacion,
        int cantidadCandidatos,
        int cuestionariosCompletos,
        boolean completa) {
}

package grupo25.impltp.dto;

import java.util.List;

/** Resultado de generar la evaluación: su id y los candidatos con sus claves de ingreso. */
public record EvaluacionGeneradaDTO(Long idEvaluacion, List<CandidatoClaveDTO> candidatos) {
}

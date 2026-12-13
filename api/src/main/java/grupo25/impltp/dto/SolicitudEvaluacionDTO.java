package grupo25.impltp.dto;

import java.util.List;

/** Candidatos elegidos (y, cuando corresponde, el puesto) para evaluar en el CU025. */
public record SolicitudEvaluacionDTO(Long idPuesto, List<String> nrosCandidato) {
}

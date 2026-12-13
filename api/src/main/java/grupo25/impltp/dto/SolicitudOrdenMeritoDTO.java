package grupo25.impltp.dto;

import java.util.List;

/** Evaluaciones sobre las que se emite el orden de mérito. Vacío o ausente equivale a "TODAS". */
public record SolicitudOrdenMeritoDTO(List<Long> idsEvaluaciones) {
}

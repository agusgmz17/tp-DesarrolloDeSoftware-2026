package grupo25.impltp.dto;

import java.util.List;

/** Candidatos cuyo cuestionario no está completo, agrupados por estado (CU028, paso 7). */
public record GrupoEstadoDTO(String estado, List<CandidatoMeritoDTO> candidatos) {
}

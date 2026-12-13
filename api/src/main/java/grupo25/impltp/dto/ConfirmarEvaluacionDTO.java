package grupo25.impltp.dto;

import java.util.List;

/** CU025, paso 12 (Finalizar): puesto y candidatos con las claves que se le mostraron al consultor. */
public record ConfirmarEvaluacionDTO(Long idPuesto, List<ClaveCandidatoDTO> candidatos) {

    public record ClaveCandidatoDTO(String nroCandidato, String claveIngreso) {
    }
}

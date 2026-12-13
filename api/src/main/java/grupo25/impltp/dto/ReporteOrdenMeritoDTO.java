package grupo25.impltp.dto;

import java.time.Instant;
import java.util.List;

/**
 * Orden de mérito de un puesto (CU028, paso 7).
 *
 * @param aprobados     cuestionarios COMPLETOS que alcanzaron la ponderación mínima de TODAS las
 *                      competencias del puesto, por puntaje descendente (este es el orden de mérito)
 * @param noAlcanzaron  cuestionarios COMPLETOS que no alcanzaron alguna ponderación mínima
 * @param restoPorEstado cuestionarios no completos, agrupados por estado
 */
public record ReporteOrdenMeritoDTO(
        PuestoDTO puesto,
        List<Long> evaluaciones,
        Instant fechaEmision,
        List<CandidatoMeritoDTO> aprobados,
        List<CandidatoMeritoDTO> noAlcanzaron,
        List<GrupoEstadoDTO> restoPorEstado) {
}

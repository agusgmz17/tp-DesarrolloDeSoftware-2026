package grupo25.impltp.dao;

import grupo25.impltp.entidades.RespuestaCuestionario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface RespuestaCuestionarioDAO extends JpaRepository<RespuestaCuestionario, Long> {

    /** Indica si algún cuestionario ya eligió ese ítem de respuesta (no se puede borrar sin romper el historial). */
    boolean existsByItemSeleccionadoId(Integer idItem);

    List<RespuestaCuestionario> findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(Long idCuestionario);

    List<RespuestaCuestionario> findByCuestionarioIdAndNumeroBloqueOrderByIdAsc(Long idCuestionario, Integer numeroBloque);

    /**
     * Id de otro cuestionario de la misma evaluación que ya tiene preguntas asignadas (el modelo de la
     * evaluación), o vacío si todavía nadie lo inició.
     */
    @Query("""
            SELECT MIN(r.cuestionario.id) FROM RespuestaCuestionario r
            WHERE r.cuestionario.evaluacion.id = :idEvaluacion AND r.cuestionario.id <> :idCuestionario
            """)
    Optional<Long> buscarCuestionarioConModelo(@Param("idEvaluacion") Long idEvaluacion,
                                               @Param("idCuestionario") Long idCuestionario);
}

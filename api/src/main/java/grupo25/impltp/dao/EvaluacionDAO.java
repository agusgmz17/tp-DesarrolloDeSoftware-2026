package grupo25.impltp.dao;

import grupo25.impltp.entidades.Evaluacion;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface EvaluacionDAO extends JpaRepository<Evaluacion, Long> {
    List<Evaluacion> findByPuestoId(Long idPuesto);

    /** Lee la evaluación con bloqueo de escritura (SELECT ... FOR UPDATE) hasta el fin de la transacción. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Evaluacion e WHERE e.id = :id")
    Optional<Evaluacion> buscarParaActualizar(@Param("id") Long id);
}

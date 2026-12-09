package grupo25.impltp.dao;

import grupo25.impltp.entidades.Evaluacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EvaluacionDAO extends JpaRepository<Evaluacion, Long> {
    List<Evaluacion> findByPuestoId(Long idPuesto);
}
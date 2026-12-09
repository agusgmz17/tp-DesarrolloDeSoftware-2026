package grupo25.impltp.dao;

import grupo25.impltp.entidades.PuestoCompetencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PuestoCompetenciaDAO extends JpaRepository<PuestoCompetencia, Long> {

    List<PuestoCompetencia> findByPuestoId(Long idPuesto);
}
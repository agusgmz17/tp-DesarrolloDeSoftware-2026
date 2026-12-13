package grupo25.impltp.dao;

import grupo25.impltp.entidades.Factor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FactorDAO extends JpaRepository<Factor, Long> {

    List<Factor> findByEliminadoFalse();

    List<Factor> findByCompetenciaIdAndEliminadoFalseOrderByNroOrdenAsc(Long idCompetencia);

    boolean existsByCodigoIgnoreCaseAndEliminadoFalse(String codigo);

    boolean existsByNombreIgnoreCaseAndEliminadoFalse(String nombre);

    boolean existsByCompetenciaIdAndNroOrdenAndEliminadoFalse(Long idCompetencia, Integer nroOrden);
}
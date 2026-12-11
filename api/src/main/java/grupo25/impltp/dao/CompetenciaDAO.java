package grupo25.impltp.dao;

import grupo25.impltp.entidades.Competencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompetenciaDAO extends JpaRepository<Competencia, Long> {

    List<Competencia> findByEliminadoFalse();

    boolean existsByCodigoIgnoreCaseAndEliminadoFalse(String codigo);

    boolean existsByNombreIgnoreCaseAndEliminadoFalse(String nombre);
}
package grupo25.impltp.dao;

import grupo25.impltp.entidades.Competencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional; // NUEVO

public interface CompetenciaDAO extends JpaRepository<Competencia, Long> {
    List<Competencia> findByEliminadoFalse();


    Optional<Competencia> findByIdAndEliminadoFalse(Long id);
}
package grupo25.impltp.dao;

import grupo25.impltp.entidades.OpcionDeRespuesta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OpcionDeRespuestaDAO extends JpaRepository<OpcionDeRespuesta, Integer> {

    List<OpcionDeRespuesta> findByEliminadoFalseOrderByNombreAsc();

    List<OpcionDeRespuesta> findByEliminadoFalseAndNombreContainingIgnoreCaseOrderByNombreAsc(String nombre);

    boolean existsByNombreIgnoreCaseAndEliminadoFalse(String nombre);
}
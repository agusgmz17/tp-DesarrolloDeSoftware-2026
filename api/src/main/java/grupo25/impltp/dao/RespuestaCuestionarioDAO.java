package grupo25.impltp.dao;

import grupo25.impltp.entidades.RespuestaCuestionario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RespuestaCuestionarioDAO extends JpaRepository<RespuestaCuestionario, Long> {

    List<RespuestaCuestionario> findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(Long idCuestionario);

    List<RespuestaCuestionario> findByCuestionarioIdAndNumeroBloqueOrderByIdAsc(Long idCuestionario, Integer numeroBloque);
}
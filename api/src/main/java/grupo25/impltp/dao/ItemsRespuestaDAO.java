package grupo25.impltp.dao;

import grupo25.impltp.entidades.ItemsRespuesta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ItemsRespuestaDAO extends JpaRepository<ItemsRespuesta, Long> {
    List<ItemsRespuesta> findByPreguntaIdOrderByOrdenAsc(Integer idPregunta);
}
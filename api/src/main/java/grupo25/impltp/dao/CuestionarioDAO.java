package grupo25.impltp.dao;

import grupo25.impltp.entidades.Cuestionario;
import grupo25.impltp.entidades.TipoEstado;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CuestionarioDAO extends JpaRepository<Cuestionario, Long> {

    Optional<Cuestionario> findFirstByCandidatoTipoDocumentoAndCandidatoNroDocumentoAndClaveIngresoAndEstadoIn(
            String tipoDocumento,
            String nroDocumento,
            String claveIngreso,
            List<TipoEstado> estados
    );
}
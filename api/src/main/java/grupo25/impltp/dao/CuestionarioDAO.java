package grupo25.impltp.dao;

import grupo25.impltp.entidades.Cuestionario;
import grupo25.impltp.entidades.TipoEstado;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CuestionarioDAO extends JpaRepository<Cuestionario, Long> {

    Optional<Cuestionario> findFirstByCandidatoTipoDocumentoAndCandidatoNroDocumentoAndClaveIngresoAndEstadoIn(
            String tipoDocumento,
            String nroDocumento,
            String claveIngreso,
            List<TipoEstado> estados
    );

    /** Cuestionarios de esos candidatos que están en alguno de esos estados (CU025, paso 6). */
    List<Cuestionario> findByCandidatoNroCandidatoInAndEstadoIn(Collection<String> nrosCandidato,
                                                                  Collection<TipoEstado> estados);
}

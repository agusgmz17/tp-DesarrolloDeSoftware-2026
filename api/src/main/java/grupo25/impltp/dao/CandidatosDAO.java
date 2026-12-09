package grupo25.impltp.dao;

import grupo25.impltp.entidades.Candidato;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CandidatosDAO extends JpaRepository<Candidato, String> {

    @Query("""
            SELECT c FROM Candidato c
            WHERE (c.eliminado = false OR c.eliminado IS NULL)
              AND (:apellido IS NULL OR :apellido = '' OR LOWER(c.apellido) LIKE LOWER(CONCAT('%', :apellido, '%')))
              AND (:nombre IS NULL OR :nombre = '' OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
              AND (:nro IS NULL OR :nro = '' OR LOWER(c.nroCandidato) LIKE LOWER(CONCAT('%', :nro, '%')))
            """)
    List<Candidato> buscarPorFiltros(
            @Param("apellido") String apellido,
            @Param("nombre") String nombre,
            @Param("nro") String nroCandidato
    );
}

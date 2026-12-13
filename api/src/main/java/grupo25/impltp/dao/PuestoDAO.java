package grupo25.impltp.dao;

import grupo25.impltp.entidades.Puesto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PuestoDAO extends JpaRepository<Puesto, Long> {

    List<Puesto> findByEliminadoFalse();
    List<Puesto> findByEliminadoFalseOrderByNombrePuestoAsc();

    boolean existsByCodigoIgnoreCaseAndEliminadoFalse(String codigo);

    boolean existsByNombrePuestoIgnoreCaseAndEliminadoFalse(String nombrePuesto);

    @Query("""
        SELECT p FROM Puesto p
        JOIN p.empresa e
        WHERE p.eliminado = false
          AND (:codigo IS NULL OR :codigo = '' OR LOWER(p.codigo) LIKE LOWER(CONCAT('%', :codigo, '%')))
          AND (:nombre IS NULL OR :nombre = '' OR LOWER(p.nombrePuesto) LIKE LOWER(CONCAT('%', :nombre, '%')))
          AND (:empresa IS NULL OR :empresa = '' OR LOWER(e.razonSocial) LIKE LOWER(CONCAT('%', :empresa, '%')))
    """)
    List<Puesto> buscarPorCriterio(
            @Param("codigo") String codigo,
            @Param("nombre") String nombre,
            @Param("empresa") String empresa
    );
}
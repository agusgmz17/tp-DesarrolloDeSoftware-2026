package grupo25.impltp.dao;

import grupo25.impltp.entidades.Pregunta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface PreguntasDAO extends JpaRepository<Pregunta, Integer> {

    @Query("""
        SELECT p FROM Pregunta p
        JOIN p.factor f
        JOIN f.competencia c
        WHERE p.eliminado = false
          AND (:competencia IS NULL OR :competencia = '' OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :competencia, '%')))
          AND (:factor IS NULL OR :factor = '' OR LOWER(f.nombre) LIKE LOWER(CONCAT('%', :factor, '%')))
          AND (:nombre IS NULL OR :nombre = '' OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
    """)
    List<Pregunta> buscarPorCriterio(
            @Param("competencia") String competencia,
            @Param("factor") String factor,
            @Param("nombre") String nombre
    );

    List<Pregunta> findByFactorIdAndEliminadoFalse(Long idFactor);

    boolean existsByFactorIdAndNombreIgnoreCaseAndEliminadoFalse(Long idFactor, String nombre);

    boolean existsByFactorIdAndEnunciadoIgnoreCaseAndEliminadoFalse(Long idFactor, String enunciado);

    boolean existsByFactorIdAndNombreIgnoreCaseAndEliminadoFalseAndIdNot(Long idFactor, String nombre, Integer id);

    boolean existsByFactorIdAndEnunciadoIgnoreCaseAndEliminadoFalseAndIdNot(Long idFactor, String enunciado, Integer id);
}
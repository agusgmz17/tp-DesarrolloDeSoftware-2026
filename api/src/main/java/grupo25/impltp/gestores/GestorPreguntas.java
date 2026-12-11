package grupo25.impltp.gestores;

import grupo25.impltp.dao.PreguntasDAO;
import grupo25.impltp.dto.PreguntaDTO;
import grupo25.impltp.entidades.Factor;
import grupo25.impltp.entidades.Pregunta;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class GestorPreguntas {

    private final PreguntasDAO preguntasDAO;
    private final GestorAuditoria gestorAuditoria;

    public GestorPreguntas(PreguntasDAO preguntasDAO, GestorAuditoria gestorAuditoria) {
        this.preguntasDAO = preguntasDAO;
        this.gestorAuditoria = gestorAuditoria;
    }

    @Transactional(readOnly = true)
    public List<PreguntaDTO> buscarPreguntas(String competencia, String factor, String nombre) {
        String comp = (competencia != null) ? competencia.trim() : "";
        String fac = (factor != null) ? factor.trim() : "";
        String nom = (nombre != null) ? nombre.trim() : "";

        if (comp.isEmpty() && fac.isEmpty() && nom.isEmpty()) {
            throw new IllegalArgumentException("Debe completarse al menos un criterio de búsqueda");
        }

        List<Pregunta> encontradas = preguntasDAO.buscarPorCriterio(comp, fac, nom);
        List<PreguntaDTO> resultado = new ArrayList<>();

        for (Pregunta p : encontradas) {
            PreguntaDTO dto = new PreguntaDTO();
            dto.setId(p.getId() != null ? p.getId().longValue() : null);
            dto.setNombre(p.getNombre());
            dto.setEnunciado(p.getEnunciado());
            dto.setDescripcion(p.getDescripcion());

            Factor f = p.getFactor();
            if (f != null) {
                dto.setIdFactor(f.getId());
                dto.setNombreFactor(f.getNombre());
                if (f.getCompetencia() != null) {
                    dto.setNombreCompetencia(f.getCompetencia().getNombre());
                }
            }

            resultado.add(dto);
        }

        return resultado;
    }

    @Transactional
    public Optional<String> darBajaPregunta(Long idPregunta, String usuario) {
        if (idPregunta == null) {
            return Optional.empty();
        }

        Optional<Pregunta> encontrada = preguntasDAO.findById(idPregunta.intValue());
        // CU023 (precondición): la pregunta debe existir; una ya eliminada se trata como inexistente.
        if (encontrada.isEmpty() || Boolean.TRUE.equals(encontrada.get().getEliminado())) {
            return Optional.empty();
        }

        Pregunta pregunta = encontrada.get();
        pregunta.setEliminado(true);
        preguntasDAO.save(pregunta);

        gestorAuditoria.registrarOperacion(
                usuario,
                "BAJA Pregunta",
                "Pregunta: " + pregunta.getNombre() + " (ID: " + pregunta.getId() + ")"
        );

        return Optional.ofNullable(pregunta.getNombre());
    }
}

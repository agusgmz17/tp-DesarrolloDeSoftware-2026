package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.BajaPreguntaDTO;
import grupo25.impltp.dto.PreguntaDTO;
import grupo25.impltp.gestores.GestorPreguntas;
import grupo25.impltp.web.NoAutenticadoException;
import grupo25.impltp.web.RecursoNoEncontradoException;
import grupo25.impltp.web.SesionActual;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * CU020 – Gestionar preguntas (búsqueda) y CU023 – Dar de baja pregunta. Solo para consultores
 * (perfil por defecto de la API).
 */
@RestController
@RequestMapping("/api/preguntas")
public class PreguntasApiController {

    private final GestorPreguntas gestorPreguntas;

    public PreguntasApiController(GestorPreguntas gestorPreguntas) {
        this.gestorPreguntas = gestorPreguntas;
    }

    /**
     * Busca preguntas por competencia, factor y/o nombre (criterio "contiene", sin distinguir
     * mayúsculas). Se debe informar al menos un criterio.
     *
     * @return las preguntas que coinciden; lista vacía si no hay ninguna
     * @throws IllegalArgumentException (HTTP 400) si no se informó ningún criterio
     */
    @GetMapping
    public List<PreguntaDTO> buscar(@RequestParam(required = false) String competencia,
                                    @RequestParam(required = false) String factor,
                                    @RequestParam(required = false) String nombre) {
        return gestorPreguntas.buscarPreguntas(competencia, factor, nombre);
    }

    /**
     * CU023: elimina lógicamente la pregunta y registra la auditoría con el usuario de la sesión.
     *
     * @throws RecursoNoEncontradoException (HTTP 404) si la pregunta no existe o ya fue eliminada
     */
    @DeleteMapping("/{id}")
    public BajaPreguntaDTO darDeBaja(@PathVariable Long id, HttpSession session) {
        String usuario = SesionActual.usuario(session).orElseThrow(NoAutenticadoException::new);

        String nombre = gestorPreguntas.darBajaPregunta(id, usuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("La pregunta no existe o ya fue eliminada."));

        return new BajaPreguntaDTO(nombre,
                "Los datos de la pregunta " + nombre + " han sido eliminados del sistema.");
    }
}

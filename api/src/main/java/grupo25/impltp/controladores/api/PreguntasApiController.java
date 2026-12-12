package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.BajaPreguntaDTO;
import grupo25.impltp.dto.PreguntaDTO;
import grupo25.impltp.gestores.GestorPreguntas;
import grupo25.impltp.web.NoAutenticadoException;
import grupo25.impltp.web.RecursoNoEncontradoException;
import grupo25.impltp.web.SesionActual;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * CU020 – Gestionar preguntas (búsqueda), CU021 – Dar de alta pregunta,
 * CU022 – Modificar pregunta y CU023 – Dar de baja pregunta.
 * Solo para consultores (perfil por defecto de la API).
 */
@RestController
@RequestMapping("/api/preguntas")
public class PreguntasApiController {

    private final GestorPreguntas gestorPreguntas;

    public PreguntasApiController(GestorPreguntas gestorPreguntas) {
        this.gestorPreguntas = gestorPreguntas;
    }

    @GetMapping
    public List<PreguntaDTO> buscar(@RequestParam(required = false) String competencia,
                                    @RequestParam(required = false) String factor,
                                    @RequestParam(required = false) String nombre) {
        return gestorPreguntas.buscarPreguntas(competencia, factor, nombre);
    }

    /**
     * CU022 (Paso 1): obtiene los datos completos de una pregunta activa con sus opciones ponderadas.
     */
    @GetMapping("/{id}")
    public PreguntaDTO obtenerPorId(@PathVariable Long id) {
        return gestorPreguntas.obtenerPreguntaPorId(id);
    }

    /**
     * CU021: registra una nueva pregunta con sus opciones de respuesta ponderadas
     * y registra la auditoría con el usuario de la sesión.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PreguntaDTO darDeAlta(@RequestBody PreguntaDTO dto, HttpSession session) {
        String usuario = SesionActual.usuario(session).orElseThrow(NoAutenticadoException::new);
        return gestorPreguntas.darAltaPregunta(dto, usuario);
    }

    /**
     * CU022: modifica los datos de una pregunta existente y registra auditoría.
     */
    @PutMapping("/{id}")
    public PreguntaDTO modificar(@PathVariable Long id,
                                 @RequestBody PreguntaDTO dto,
                                 HttpSession session) {
        String usuario = SesionActual.usuario(session).orElseThrow(NoAutenticadoException::new);
        return gestorPreguntas.modificarPregunta(id, dto, usuario);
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
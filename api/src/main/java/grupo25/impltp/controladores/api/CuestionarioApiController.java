package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.CuestionarioDTO;
import grupo25.impltp.dto.RespuestasBloqueDTO;
import grupo25.impltp.dto.ResultadoBloqueDTO;
import grupo25.impltp.gestores.GestorCuestionarios;
import grupo25.impltp.web.NoAutenticadoException;
import grupo25.impltp.web.RequiereRol;
import grupo25.impltp.web.RolSesion;
import grupo25.impltp.web.SesionActual;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * CU026 – Completar cuestionario. Solo para candidatos: el cuestionario es el que quedó
 * asociado a la sesión al autenticarse (CU001, flujo 3.A), así que un candidato nunca puede
 * indicar el id de otro cuestionario.
 *
 * <p>Los errores de precondición (cuestionario vencido, accesos excedidos, etc.) llegan como
 * {@code 409} con el mensaje a mostrar; el cancelar del flujo 2.A es simplemente cerrar la sesión
 * ({@code POST /api/auth/logout}).</p>
 */
@RestController
@RequestMapping("/api/cuestionario")
@RequiereRol(RolSesion.CANDIDATO)
public class CuestionarioApiController {

    /** Cartel del paso 8 del flujo principal. */
    static final String MENSAJE_COMPLETADO = "El cuestionario ha sido completado con éxito.";

    private final GestorCuestionarios gestorCuestionarios;

    public CuestionarioApiController(GestorCuestionarios gestorCuestionarios) {
        this.gestorCuestionarios = gestorCuestionarios;
    }

    /**
     * Datos para la pantalla "Cuestionario – Instrucciones" (paso 1). Si el {@code estado} es
     * {@code EN_PROCESO} el candidato ya había ingresado: el front debe saltar al bloque pendiente (FA 1.C).
     */
    @GetMapping
    public CuestionarioDTO instrucciones(HttpSession session) {
        return gestorCuestionarios.obtenerCuestionarioActivo(idCuestionario(session));
    }

    /** Botón Aceptar de las instrucciones (pasos 2 y 3): sortea preguntas, pasa a EN_PROCESO y devuelve el primer bloque. */
    @PostMapping("/iniciar")
    public CuestionarioDTO iniciar(HttpSession session) {
        Long id = idCuestionario(session);
        gestorCuestionarios.iniciarCuestionario(id);
        return gestorCuestionarios.obtenerBloqueActual(id);
    }

    /** Bloque que todavía no fue respondido (paso 4 y FA 1.C). */
    @GetMapping("/bloque")
    public CuestionarioDTO bloqueActual(HttpSession session) {
        return gestorCuestionarios.obtenerBloqueActual(idCuestionario(session));
    }

    /**
     * Guarda el bloque (pasos 5 a 8). Si era el último, el cuestionario queda COMPLETO y se
     * calculan los resultados; si no, se devuelve el siguiente bloque.
     *
     * @throws IllegalArgumentException (HTTP 400) si faltan respuestas (el mensaje indica cuáles)
     *         o el bloque no es el pendiente
     */
    @PostMapping("/bloque")
    public ResultadoBloqueDTO guardarBloque(@Valid @RequestBody RespuestasBloqueDTO cuerpo, HttpSession session) {
        Long id = idCuestionario(session);
        boolean finalizado = gestorCuestionarios.guardarRespuestasBloque(id, cuerpo.numeroBloque(), cuerpo.respuestas());
        if (finalizado) {
            return new ResultadoBloqueDTO(true, MENSAJE_COMPLETADO, null);
        }
        return new ResultadoBloqueDTO(false, null, gestorCuestionarios.obtenerBloqueActual(id));
    }

    private Long idCuestionario(HttpSession session) {
        return SesionActual.idCuestionario(session).orElseThrow(NoAutenticadoException::new);
    }
}

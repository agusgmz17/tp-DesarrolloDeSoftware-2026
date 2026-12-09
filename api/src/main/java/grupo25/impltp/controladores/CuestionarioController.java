package grupo25.impltp.controladores;

import grupo25.impltp.dto.CuestionarioDTO;
import grupo25.impltp.entidades.Cuestionario;
import grupo25.impltp.entidades.TipoEstado;
import grupo25.impltp.gestores.GestorCuestionarios;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/cuestionario")
public class CuestionarioController {

    private static final String SESSION_CUESTIONARIO_ID = "idCuestionarioActual";

    private final GestorCuestionarios gestorCuestionarios;

    public CuestionarioController(GestorCuestionarios gestorCuestionarios) {
        this.gestorCuestionarios = gestorCuestionarios;
    }

    // 1. Pantalla de acceso del candidato (CU001 - FA 3.A)
    @GetMapping
    public String mostrarAcceso(HttpSession session) {
        session.removeAttribute(SESSION_CUESTIONARIO_ID);
        return "cuestionario/acceso";
    }

    // 2. Validar credenciales del candidato
    @PostMapping("/ingresar")
    public String validarAcceso(@RequestParam String tipoDocumento,
                                @RequestParam String nroDocumento,
                                @RequestParam String clave,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        try {
            Cuestionario c = gestorCuestionarios.validarIngresoCandidato(
                    tipoDocumento.trim(),
                    nroDocumento.trim(),
                    clave.trim()
            );
            session.setAttribute(SESSION_CUESTIONARIO_ID, c.getId());

            // FA 1.C: si ya estaba EN_PROCESO, retoma directo en el bloque pendiente
            if (c.getEstado() == TipoEstado.EN_PROCESO) {
                return "redirect:/cuestionario/bloque";
            }
            return "redirect:/cuestionario/instrucciones";

        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/cuestionario";
        }
    }

    // 3. Pantalla 1: Instrucciones (Paso 1)
    @GetMapping("/instrucciones")
    public String mostrarInstrucciones(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Long idCuestionario = (Long) session.getAttribute(SESSION_CUESTIONARIO_ID);
        if (idCuestionario == null) {
            return "redirect:/cuestionario";
        }
        try {
            CuestionarioDTO dto = gestorCuestionarios.obtenerCuestionarioActivo(idCuestionario);
            model.addAttribute("cuestionario", dto);
            return "cuestionario/instrucciones";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/cuestionario";
        }
    }

    // 4. Botón ACEPTAR instrucciones -> sortea preguntas y pasa a EN_PROCESO (Pasos 2 y 3)
    @PostMapping("/iniciar")
    public String iniciarCuestionario(HttpSession session, RedirectAttributes redirectAttributes) {
        Long idCuestionario = (Long) session.getAttribute(SESSION_CUESTIONARIO_ID);
        if (idCuestionario == null) {
            return "redirect:/cuestionario";
        }
        try {
            gestorCuestionarios.iniciarCuestionario(idCuestionario);
            return "redirect:/cuestionario/bloque";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/cuestionario/instrucciones";
        }
    }

    // 5. Pantalla 2: Bloque actual del wizard (Paso 4)
    @GetMapping("/bloque")
    public String mostrarBloque(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Long idCuestionario = (Long) session.getAttribute(SESSION_CUESTIONARIO_ID);
        if (idCuestionario == null) {
            return "redirect:/cuestionario";
        }
        try {
            CuestionarioDTO dto = gestorCuestionarios.obtenerBloqueActual(idCuestionario);
            model.addAttribute("cuestionario", dto);
            return "cuestionario/bloque";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/cuestionario";
        }
    }

    // 6. Guardar bloque y avanzar al siguiente o finalizar (Pasos 5, 6, 7 y 8)
    @PostMapping("/bloque")
    public String guardarBloque(@RequestParam Integer numeroBloque,
                                @RequestParam Map<String, String> allParams,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        Long idCuestionario = (Long) session.getAttribute(SESSION_CUESTIONARIO_ID);
        if (idCuestionario == null) {
            return "redirect:/cuestionario";
        }

        Map<Long, Long> respuestasPorPregunta = new HashMap<>();
        for (Map.Entry<String, String> entry : allParams.entrySet()) {
            if (entry.getKey().startsWith("pregunta_") && entry.getValue() != null && !entry.getValue().isBlank()) {
                Long idPregunta = Long.parseLong(entry.getKey().substring("pregunta_".length()));
                Long idItem = Long.parseLong(entry.getValue());
                respuestasPorPregunta.put(idPregunta, idItem);
            }
        }

        try {
            boolean finalizado = gestorCuestionarios.guardarRespuestasBloque(
                    idCuestionario, numeroBloque, respuestasPorPregunta);

            if (finalizado) {
                session.removeAttribute(SESSION_CUESTIONARIO_ID);
                return "redirect:/cuestionario/completado";
            }
            return "redirect:/cuestionario/bloque";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/cuestionario/bloque";
        }
    }

    // 7. Pantalla 3: Cuestionario completado con éxito (Paso 8)
    @GetMapping("/completado")
    public String mostrarCompletado() {
        return "cuestionario/completado";
    }

    // 8. Botón CANCELAR (FA 2.A)
    @GetMapping("/cancelar")
    public String cancelar(HttpSession session) {
        session.removeAttribute(SESSION_CUESTIONARIO_ID);
        return "redirect:/";
    }
}

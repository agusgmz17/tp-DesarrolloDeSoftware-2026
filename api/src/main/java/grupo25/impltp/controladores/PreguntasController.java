package grupo25.impltp.controladores;

import grupo25.impltp.dto.PreguntaDTO;
import grupo25.impltp.gestores.GestorPreguntas;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
public class PreguntasController {

    private final GestorPreguntas gestorPreguntas;

    public PreguntasController(GestorPreguntas gestorPreguntas) {
        this.gestorPreguntas = gestorPreguntas;
    }

    @GetMapping("/preguntas")
    public String preguntas(HttpSession session) {
        if (session.getAttribute(HomeController.SESSION_USUARIO_CONSULTOR) == null) {
            return "redirect:/login";
        }
        return "preguntas/preguntas";
    }

    @GetMapping("/preguntas/buscar")
    public String buscarPreguntas(
            @RequestParam(required = false) String competencia,
            @RequestParam(required = false) String factor,
            @RequestParam(required = false) String nombre,
            HttpSession session,
            Model model
    ) {
        if (session.getAttribute(HomeController.SESSION_USUARIO_CONSULTOR) == null) {
            return "redirect:/login";
        }

        String comp = (competencia != null) ? competencia.trim() : "";
        String fac = (factor != null) ? factor.trim() : "";
        String nom = (nombre != null) ? nombre.trim() : "";

        if (comp.isEmpty() && fac.isEmpty() && nom.isEmpty()) {
            model.addAttribute("errorBusqueda", "Debe completarse al menos un criterio de búsqueda");
            model.addAttribute("competencia", competencia);
            model.addAttribute("factor", factor);
            model.addAttribute("nombre", nombre);
            return "preguntas/preguntas";
        }

        List<PreguntaDTO> preguntas = gestorPreguntas.buscarPreguntas(comp, fac, nom);
        model.addAttribute("competencia", comp);
        model.addAttribute("factor", fac);
        model.addAttribute("nombre", nom);
        model.addAttribute("preguntas", preguntas);
        return "preguntas/resultados-preguntas";
    }

    @PostMapping("/preguntas/eliminar")
    public String eliminarPregunta(
            @RequestParam Long idSeleccionado,
            @RequestParam(required = false) String competencia,
            @RequestParam(required = false) String factor,
            @RequestParam(required = false) String nombre,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        String usuarioConsultor = (String) session.getAttribute(HomeController.SESSION_USUARIO_CONSULTOR);
        if (usuarioConsultor == null) {
            return "redirect:/login";
        }

        Optional<String> nombreEliminada = gestorPreguntas.darBajaPregunta(idSeleccionado, usuarioConsultor);
        nombreEliminada.ifPresent(nombrePregunta ->
                redirectAttributes.addFlashAttribute(
                        "mensajeExito",
                        "Los datos de la pregunta " + nombrePregunta + " han sido eliminados del sistema."
                )
        );

        redirectAttributes.addAttribute("competencia", competencia != null ? competencia : "");
        redirectAttributes.addAttribute("factor", factor != null ? factor : "");
        redirectAttributes.addAttribute("nombre", nombre != null ? nombre : "");
        return "redirect:/preguntas/buscar";
    }
}

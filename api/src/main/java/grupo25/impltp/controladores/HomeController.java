package grupo25.impltp.controladores;

import grupo25.impltp.gestores.GestorAutenticacion;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HomeController {

    public static final String SESSION_USUARIO_CONSULTOR = "usuarioConsultor";

    private final GestorAutenticacion gestorAutenticacion;

    public HomeController(GestorAutenticacion gestorAutenticacion) {
        this.gestorAutenticacion = gestorAutenticacion;
    }

    @GetMapping("/")
    public String inicio(HttpSession session) {
        session.removeAttribute(SESSION_USUARIO_CONSULTOR);
        return "inicio";
    }

    @GetMapping("/login")
    public String mostrarLogin(HttpSession session) {
        session.removeAttribute(SESSION_USUARIO_CONSULTOR);
        return "login";
    }

    @PostMapping("/login")
    public String validarLogin(@RequestParam String usuario,
                               @RequestParam String contrasenia,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        String nombreLimpio = usuario != null ? usuario.trim() : "";
        if (Boolean.TRUE.equals(gestorAutenticacion.autenticarUsuario(nombreLimpio, contrasenia))) {
            session.setAttribute(SESSION_USUARIO_CONSULTOR, nombreLimpio);
            return "redirect:/menu";
        }

        redirectAttributes.addFlashAttribute("error", "El usuario o la contraseña no son válidos.");
        return "redirect:/login";
    }

    @GetMapping("/menu")
    public String menuPrincipal(HttpSession session) {
        if (session.getAttribute(SESSION_USUARIO_CONSULTOR) == null) {
            return "redirect:/login";
        }
        return "index";
    }

    @GetMapping("/logout")
    public String salir(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}

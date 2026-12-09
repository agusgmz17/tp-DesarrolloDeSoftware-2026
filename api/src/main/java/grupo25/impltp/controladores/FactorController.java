package grupo25.impltp.controladores;

import grupo25.impltp.dto.FactorDTO;
import grupo25.impltp.entidades.Competencia;
import grupo25.impltp.gestores.GestorFactor;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.IntStream;

@Controller
public class FactorController {

    private static final int MAX_NRO_ORDEN = 10;

    private final GestorFactor gestorFactor;

    public FactorController(GestorFactor gestorFactor) {
        this.gestorFactor = gestorFactor;
    }

    @GetMapping("/factores/alta")
    public String mostrarAltaFactor(HttpSession session, Model model) {
        if (session.getAttribute(HomeController.SESSION_USUARIO_CONSULTOR) == null) {
            return "redirect:/login";
        }

        cargarDatosPantalla(model);
        if (!model.containsAttribute("factorForm")) {
            model.addAttribute("factorForm", new FactorDTO());
        }

        return "factores/alta-factor";
    }

    @PostMapping("/factores/alta")
    public String registrarFactor(
            @ModelAttribute("factorForm") FactorDTO factorForm,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        String usuarioConsultor = (String) session.getAttribute(HomeController.SESSION_USUARIO_CONSULTOR);
        if (usuarioConsultor == null) {
            return "redirect:/login";
        }

        GestorFactor.ResultadoAltaFactor resultado = gestorFactor.crearFactor(factorForm, usuarioConsultor);

        if (!resultado.isExito()) {
            cargarDatosPantalla(model);
            model.addAttribute("errores", resultado.getErrores());
            model.addAttribute("factorForm", factorForm);
            return "factores/alta-factor";
        }

        // Pasos 3 y 4 del CU17
        redirectAttributes.addFlashAttribute(
                "mensajeExito",
                "El factor " + resultado.getNombreFactor() + " se ha creado correctamente ¿Desea cargar otro?"
        );
        return "redirect:/factores/alta";
    }

    private void cargarDatosPantalla(Model model) {
        List<Competencia> competencias = gestorFactor.obtenerCompetenciasActivas();
        List<Integer> opcionesOrden = IntStream.rangeClosed(1, MAX_NRO_ORDEN).boxed().toList();

        model.addAttribute("competencias", competencias);
        model.addAttribute("opcionesOrden", opcionesOrden);
        model.addAttribute("sinCompetencias", competencias.isEmpty());
    }
}
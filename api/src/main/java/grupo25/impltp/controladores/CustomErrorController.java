package grupo25.impltp.controladores;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String manejarError(HttpServletRequest request, Model model) {
        Object statusAttr = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Integer statusCode = null;
        if (statusAttr != null) {
            try {
                statusCode = Integer.valueOf(statusAttr.toString());
            } catch (NumberFormatException ignored) {
                statusCode = null;
            }
        }

        boolean enDesarrollo = (statusCode == null || statusCode == HttpStatus.NOT_FOUND.value());

        if (enDesarrollo) {
            model.addAttribute("enDesarrollo", true);
            model.addAttribute("titulo", "Funcionalidad en desarrollo");
            model.addAttribute("mensaje", "Esta funcionalidad aún se encuentra en desarrollo y no está disponible por el momento.");
        } else {
            model.addAttribute("enDesarrollo", false);
            model.addAttribute("codigoError", statusCode);
            model.addAttribute("titulo", "Ocurrió un error");
            model.addAttribute("mensaje", "Ocurrió un error inesperado al procesar la solicitud. Por favor, intente nuevamente o vuelva al menú principal.");
        }

        return "error";
    }
}

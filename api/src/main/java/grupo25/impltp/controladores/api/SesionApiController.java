package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.SesionDTO;
import grupo25.impltp.web.SesionActual;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Consulta y cierre de sesión (botón Salir del CU001). Los endpoints de <em>login</em>
 * ({@code POST /api/auth/consultor} y {@code POST /api/auth/candidato}) son el CU001 en sí
 * y se agregan en este mismo paquete.
 */
@RestController
@RequestMapping("/api/auth")
public class SesionApiController {

    @GetMapping("/sesion")
    public SesionDTO sesion(HttpSession session) {
        return SesionActual.rol(session)
                .map(rol -> new SesionDTO(true, rol.name(), SesionActual.usuario(session).orElse(null)))
                .orElseGet(SesionDTO::anonima);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpSession session) {
        SesionActual.cerrar(session);
    }
}

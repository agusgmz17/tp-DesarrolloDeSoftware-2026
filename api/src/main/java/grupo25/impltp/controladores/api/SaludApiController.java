package grupo25.impltp.controladores.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Endpoint público para comprobar que la API responde (y que el proxy de Next.js funciona). */
@RestController
@RequestMapping("/api")
public class SaludApiController {

    @GetMapping("/salud")
    public Map<String, String> salud() {
        return Map.of("estado", "ok");
    }
}

package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.LoginCandidatoDTO;
import grupo25.impltp.dto.SesionDTO;
import grupo25.impltp.entidades.Cuestionario;
import grupo25.impltp.gestores.GestorCuestionarios;
import grupo25.impltp.web.NoAutenticadoException;
import grupo25.impltp.web.RolSesion;
import grupo25.impltp.web.SesionActual;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * CU001 – Autenticar usuario, flujo alternativo 3.A ("Realizar cuestionario"). Tras el ingreso,
 * el sistema continúa con el CU026 (Realizar cuestionario).
 */
@RestController
@RequestMapping("/api/auth")
public class AutenticacionCandidatoApiController {

    private final GestorCuestionarios gestorCuestionarios;

    public AutenticacionCandidatoApiController(GestorCuestionarios gestorCuestionarios) {
        this.gestorCuestionarios = gestorCuestionarios;
    }

    /**
     * Ingreso del candidato (pasos 3.A.1 a 3.A.3).
     *
     * @return la sesión resultante, con perfil {@link RolSesion#CANDIDATO}
     * @throws NoAutenticadoException (HTTP 401) si no existe el candidato, o un cuestionario activo
     *         o en proceso, o la clave no corresponde (flujo 3.A.2.1); el mensaje es el del caso de uso
     * @throws IllegalStateException (HTTP 409) si el cuestionario venció o superó los accesos máximos
     *         (precondiciones del CU026); el cuestionario pasa al estado que corresponda
     */
    @PostMapping("/candidato")
    public SesionDTO loginCandidato(@Valid @RequestBody LoginCandidatoDTO datos, HttpServletRequest request) {
        Cuestionario cuestionario;
        try {
            cuestionario = gestorCuestionarios.validarIngresoCandidato(
                    datos.tipoDocumento().trim(), datos.nroDocumento().trim(), datos.clave().trim());
        } catch (IllegalArgumentException e) {
            throw new NoAutenticadoException(e.getMessage());
        }

        HttpSession session = request.getSession(true);
        request.changeSessionId(); // evita la fijación de sesión
        SesionActual.iniciarCandidato(session, cuestionario.getId());
        return new SesionDTO(true, RolSesion.CANDIDATO.name(), null);
    }
}

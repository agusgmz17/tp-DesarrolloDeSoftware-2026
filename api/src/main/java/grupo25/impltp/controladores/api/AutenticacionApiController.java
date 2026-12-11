package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.LoginConsultorDTO;
import grupo25.impltp.dto.SesionDTO;
import grupo25.impltp.gestores.GestorAutenticacion;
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
 * CU001 – Autenticar usuario. El login del candidato se agrega en este mismo controlador
 * ({@code POST /api/auth/candidato}); consulta y cierre de sesión están en {@link SesionApiController}.
 */
@RestController
@RequestMapping("/api/auth")
public class AutenticacionApiController {

    /** Mensaje exacto del flujo alternativo 5.A.1 del CU001. */
    static final String MENSAJE_CREDENCIALES_INVALIDAS = "El usuario o la contraseña no son válidos";

    private final GestorAutenticacion gestorAutenticacion;

    public AutenticacionApiController(GestorAutenticacion gestorAutenticacion) {
        this.gestorAutenticacion = gestorAutenticacion;
    }

    /**
     * Ingreso del consultor (flujo principal, pasos 4 a 6).
     *
     * @return la sesión resultante, con perfil {@link RolSesion#CONSULTOR}
     * @throws NoAutenticadoException (HTTP 401) si el usuario o la contraseña no son válidos
     */
    @PostMapping("/consultor")
    public SesionDTO loginConsultor(@Valid @RequestBody LoginConsultorDTO credenciales,
                                    HttpServletRequest request) {
        String nombre = GestorAutenticacion.normalizarUsuario(credenciales.usuario());

        if (!Boolean.TRUE.equals(gestorAutenticacion.autenticarUsuario(nombre, credenciales.contrasenia()))) {
            throw new NoAutenticadoException(MENSAJE_CREDENCIALES_INVALIDAS);
        }

        HttpSession session = request.getSession(true);
        request.changeSessionId(); // evita la fijación de sesión
        SesionActual.iniciarConsultor(session, nombre);
        return new SesionDTO(true, RolSesion.CONSULTOR.name(), nombre);
    }
}

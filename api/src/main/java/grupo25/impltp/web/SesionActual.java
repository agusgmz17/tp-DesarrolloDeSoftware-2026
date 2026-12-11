package grupo25.impltp.web;

import jakarta.servlet.http.HttpSession;

import java.util.Optional;

/**
 * Punto único de acceso a la sesión HTTP de la API. Ningún controlador ni gestor debería
 * leer o escribir atributos de sesión "a mano": se hace siempre a través de esta clase.
 *
 * <p>Para el consultor también se escribe el atributo histórico {@code usuarioConsultor},
 * de modo que las pantallas Thymeleaf ya existentes sigan funcionando con la misma sesión.</p>
 */
public final class SesionActual {

    static final String ATTR_ROL = "sesion.rol";
    static final String ATTR_USUARIO = "sesion.usuario";
    static final String ATTR_ID_CUESTIONARIO = "sesion.idCuestionario";
    /** Atributo que usan los controladores Thymeleaf existentes (HomeController). */
    static final String ATTR_LEGACY_CONSULTOR = "usuarioConsultor";

    private SesionActual() {
    }

    /** Registra en la sesión a un consultor autenticado. */
    public static void iniciarConsultor(HttpSession session, String nombreUsuario) {
        session.setAttribute(ATTR_ROL, RolSesion.CONSULTOR);
        session.setAttribute(ATTR_USUARIO, nombreUsuario);
        session.setAttribute(ATTR_LEGACY_CONSULTOR, nombreUsuario);
        session.removeAttribute(ATTR_ID_CUESTIONARIO);
    }

    /** Registra en la sesión a un candidato que ingresó a completar su cuestionario. */
    public static void iniciarCandidato(HttpSession session, Long idCuestionario) {
        session.removeAttribute(ATTR_LEGACY_CONSULTOR);
        session.removeAttribute(ATTR_USUARIO);
        session.setAttribute(ATTR_ROL, RolSesion.CANDIDATO);
        session.setAttribute(ATTR_ID_CUESTIONARIO, idCuestionario);
    }

    /** Cierra la sesión (botón Salir). */
    public static void cerrar(HttpSession session) {
        session.invalidate();
    }

    public static Optional<RolSesion> rol(HttpSession session) {
        if (session == null) {
            return Optional.empty();
        }
        return Optional.ofNullable((RolSesion) session.getAttribute(ATTR_ROL));
    }

    /** Nombre del usuario consultor autenticado, si lo hay. */
    public static Optional<String> usuario(HttpSession session) {
        if (session == null) {
            return Optional.empty();
        }
        return Optional.ofNullable((String) session.getAttribute(ATTR_USUARIO));
    }

    /** Id del cuestionario con el que ingresó el candidato, si lo hay. */
    public static Optional<Long> idCuestionario(HttpSession session) {
        if (session == null) {
            return Optional.empty();
        }
        return Optional.ofNullable((Long) session.getAttribute(ATTR_ID_CUESTIONARIO));
    }
}

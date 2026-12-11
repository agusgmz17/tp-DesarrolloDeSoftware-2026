package grupo25.impltp.gestores;

import grupo25.impltp.dao.UsuarioDAO;
import grupo25.impltp.servicios.ServicioAutenticacionLDAP;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/**
 * CU001 – Autenticar usuario (flujo del consultor).
 *
 * <p>Reglas del caso de uso: el identificador de usuario se maneja SIEMPRE en mayúsculas y el
 * LDAP de la organización define un máximo de {@value #MAX_USUARIO} caracteres para el usuario y
 * {@value #MAX_CONTRASENIA} para la contraseña.</p>
 */
@Service
public class GestorAutenticacion {

    /** Longitud máxima del identificador de usuario definida por el LDAP. */
    public static final int MAX_USUARIO = 15;
    /** Longitud máxima de la contraseña definida por el LDAP. */
    public static final int MAX_CONTRASENIA = 20;

    private final UsuarioDAO usuarioDAO;
    private final ServicioAutenticacionLDAP servicioAutenticacionLDAP;

    public GestorAutenticacion(UsuarioDAO usuarioDAO, ServicioAutenticacionLDAP servicioAutenticacionLDAP) {
        this.usuarioDAO = usuarioDAO;
        this.servicioAutenticacionLDAP = servicioAutenticacionLDAP;
    }

    /**
     * Forma canónica del identificador de usuario: sin espacios en los extremos y en mayúsculas,
     * sin importar cómo se haya tipeado (estado de la tecla bloq mayús).
     *
     * @return el usuario normalizado, o {@code null} si el valor recibido es {@code null}
     */
    public static String normalizarUsuario(String usuario) {
        return usuario == null ? null : usuario.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Valida usuario y contraseña: el usuario debe existir en el sistema y el LDAP debe aceptar
     * las credenciales.
     *
     * @return {@code true} si las credenciales son correctas; {@code false} si faltan datos,
     *         exceden los máximos del LDAP, el usuario no existe o el LDAP las rechaza
     */
    @Transactional(readOnly = true)
    public Boolean autenticarUsuario(String usuario, String contrasenia) {
        if (usuario == null || usuario.isBlank() || contrasenia == null || contrasenia.isBlank()) {
            return false;
        }
        String nombre = normalizarUsuario(usuario);
        if (nombre.length() > MAX_USUARIO || contrasenia.length() > MAX_CONTRASENIA) {
            return false;
        }
        return usuarioDAO.existsById(nombre)
                && Boolean.TRUE.equals(servicioAutenticacionLDAP.autenticar(nombre, contrasenia));
    }
}

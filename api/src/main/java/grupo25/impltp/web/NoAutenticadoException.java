package grupo25.impltp.web;

/** No hay sesión iniciada o las credenciales son inválidas. Se traduce a HTTP 401. */
public class NoAutenticadoException extends RuntimeException {
    public NoAutenticadoException() {
        super("Debe autenticarse para acceder a esta funcionalidad.");
    }

    /** Para rechazar un intento de login con un mensaje específico del caso de uso. */
    public NoAutenticadoException(String mensaje) {
        super(mensaje);
    }
}

package grupo25.impltp.web;

/** No hay sesión iniciada. Se traduce a HTTP 401. */
public class NoAutenticadoException extends RuntimeException {
    public NoAutenticadoException() {
        super("Debe autenticarse para acceder a esta funcionalidad.");
    }
}

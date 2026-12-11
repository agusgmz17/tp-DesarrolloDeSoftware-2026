package grupo25.impltp.web;

/** Hay sesión pero el perfil no alcanza para la operación. Se traduce a HTTP 403. */
public class AccesoDenegadoException extends RuntimeException {
    public AccesoDenegadoException() {
        super("Su perfil no tiene acceso a esta funcionalidad.");
    }
}

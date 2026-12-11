package grupo25.impltp.web;

/** El recurso pedido (pregunta, puesto, etc.) no existe. Se traduce a HTTP 404. */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}

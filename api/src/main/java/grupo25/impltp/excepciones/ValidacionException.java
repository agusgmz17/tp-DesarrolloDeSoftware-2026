package grupo25.impltp.excepciones;

import java.util.List;

public class ValidacionException extends RuntimeException {
    private final List<String> errores;

    public ValidacionException(List<String> errores) {
        super(String.join(" | ", errores));
        this.errores = errores;
    }

    public List<String> getErrores() {
        return errores;
    }
}
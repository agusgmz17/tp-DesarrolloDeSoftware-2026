package grupo25.impltp.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

/**
 * Autoriza cada request a {@code /api/**} según el perfil guardado en la sesión.
 * Lanza {@link NoAutenticadoException} (401) o {@link AccesoDenegadoException} (403),
 * que {@link GlobalExceptionHandler} convierte en un {@link ApiError}.
 */
public class AuthInterceptor implements HandlerInterceptor {

    private static final RolSesion[] POR_DEFECTO = {RolSesion.CONSULTOR};

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod metodo)) {
            return true; // recursos estáticos u otros handlers que no son controladores
        }

        RolSesion rol = SesionActual.rol(request.getSession(false))
                .orElseThrow(NoAutenticadoException::new);

        if (!Arrays.asList(rolesPermitidos(metodo)).contains(rol)) {
            throw new AccesoDenegadoException();
        }
        return true;
    }

    private RolSesion[] rolesPermitidos(HandlerMethod metodo) {
        RequiereRol enMetodo = metodo.getMethodAnnotation(RequiereRol.class);
        if (enMetodo != null) {
            return enMetodo.value();
        }
        RequiereRol enClase = metodo.getBeanType().getAnnotation(RequiereRol.class);
        return enClase != null ? enClase.value() : POR_DEFECTO;
    }
}

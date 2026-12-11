package grupo25.impltp.web;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Indica qué perfiles pueden invocar un endpoint de la API. Se puede poner en la clase o en el
 * método (el método tiene prioridad).
 *
 * <p>Si un endpoint bajo {@code /api/**} no tiene esta anotación, se exige {@link RolSesion#CONSULTOR}:
 * "cualquier funcionalidad del sistema debe percibirse como una extensión del CU001". Los endpoints
 * públicos (login, salud) se excluyen por ruta en {@code WebConfig}.</p>
 */
@Documented
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiereRol {
    RolSesion[] value();
}

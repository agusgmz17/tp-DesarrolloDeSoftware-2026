package grupo25.impltp.config;

import grupo25.impltp.web.AuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Protege la API REST. Las pantallas Thymeleaf (fuera de {@code /api}) no se ven afectadas.
 *
 * <p>No hace falta CORS: el frontend de Next.js reenvía {@code /api/*} a este servidor
 * (ver {@code frontend/next.config.ts}), así que el navegador siempre habla con un único origen.</p>
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AuthInterceptor())
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/**", "/api/salud");
    }
}

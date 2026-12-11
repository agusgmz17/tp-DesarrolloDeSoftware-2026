package grupo25.impltp.web;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.web.method.HandlerMethod;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthInterceptorTest {

    /** Controlador de prueba: sin anotación exige CONSULTOR. */
    static class ControladorSinAnotacion {
        public void operacion() {
        }
    }

    @RequiereRol(RolSesion.CANDIDATO)
    static class ControladorDeCandidato {
        public void operacion() {
        }

        @RequiereRol({RolSesion.CANDIDATO, RolSesion.CONSULTOR})
        public void operacionAbierta() {
        }
    }

    private final AuthInterceptor interceptor = new AuthInterceptor();

    private HandlerMethod handler(Object bean, String metodo) throws NoSuchMethodException {
        return new HandlerMethod(bean, bean.getClass().getMethod(metodo));
    }

    private MockHttpServletRequest requestConSesion(MockHttpSession session) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setSession(session);
        return request;
    }

    @Test
    void sinSesionLanzaNoAutenticado() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest(); // sin sesión creada
        HandlerMethod h = handler(new ControladorSinAnotacion(), "operacion");

        assertThrows(NoAutenticadoException.class,
                () -> interceptor.preHandle(request, new MockHttpServletResponse(), h));
    }

    @Test
    void consultorAccedeAEndpointSinAnotacion() throws Exception {
        MockHttpSession session = new MockHttpSession();
        SesionActual.iniciarConsultor(session, "CONSULTOR");
        HandlerMethod h = handler(new ControladorSinAnotacion(), "operacion");

        assertTrue(interceptor.preHandle(requestConSesion(session), new MockHttpServletResponse(), h));
    }

    @Test
    void candidatoNoAccedeAEndpointDeConsultor() throws Exception {
        MockHttpSession session = new MockHttpSession();
        SesionActual.iniciarCandidato(session, 7L);
        HandlerMethod h = handler(new ControladorSinAnotacion(), "operacion");

        assertThrows(AccesoDenegadoException.class,
                () -> interceptor.preHandle(requestConSesion(session), new MockHttpServletResponse(), h));
    }

    @Test
    void anotacionDeClaseAplicaYLaDeMetodoTienePrioridad() throws Exception {
        MockHttpSession session = new MockHttpSession();
        SesionActual.iniciarConsultor(session, "CONSULTOR");
        MockHttpServletRequest request = requestConSesion(session);
        MockHttpServletResponse response = new MockHttpServletResponse();

        // La clase exige CANDIDATO: el consultor no entra...
        HandlerMethod deClase = handler(new ControladorDeCandidato(), "operacion");
        assertThrows(AccesoDenegadoException.class, () -> interceptor.preHandle(request, response, deClase));

        // ...pero el método abre el acceso a ambos perfiles.
        HandlerMethod deMetodo = handler(new ControladorDeCandidato(), "operacionAbierta");
        assertDoesNotThrow(() -> interceptor.preHandle(request, response, deMetodo));
    }

    @Test
    void handlersQueNoSonControladoresPasanSinControl() {
        assertTrue(interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), new Object()));
    }
}

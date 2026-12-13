package grupo25.impltp.web;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    private final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/prueba");

    @Test
    void datoInvalidoEs400ConElMensajeDeLaExcepcion() {
        ResponseEntity<ApiError> r = handler.datoInvalido(new IllegalArgumentException("Dato malo"), request);

        assertEquals(HttpStatus.BAD_REQUEST, r.getStatusCode());
        assertEquals("Dato malo", r.getBody().mensaje());
        assertEquals("/api/prueba", r.getBody().path());
        assertNotNull(r.getBody().timestamp());
    }

    @Test
    void recursoNoEncontradoEs404() {
        ResponseEntity<ApiError> r = handler.noEncontrado(new RecursoNoEncontradoException("No existe"), request);

        assertEquals(HttpStatus.NOT_FOUND, r.getStatusCode());
        assertEquals("No existe", r.getBody().mensaje());
    }

    @Test
    void estadoInvalidoEs409() {
        ResponseEntity<ApiError> r = handler.estadoInvalido(new IllegalStateException("No se puede"), request);

        assertEquals(HttpStatus.CONFLICT, r.getStatusCode());
        assertEquals("No se puede", r.getBody().mensaje());
    }

    @Test
    void violacionDeIntegridadEs409YNoFiltraElDetalleDeLaBase() {
        ResponseEntity<ApiError> r = handler.integridadDeDatos(
                new DataIntegrityViolationException("FK violation en respuesta_cuestionario"), request);

        assertEquals(HttpStatus.CONFLICT, r.getStatusCode());
        assertTrue(!r.getBody().mensaje().contains("FK"));
    }

    @Test
    void noAutenticadoEs401YAccesoDenegadoEs403() {
        assertEquals(HttpStatus.UNAUTHORIZED,
                handler.noAutenticado(new NoAutenticadoException(), request).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN,
                handler.accesoDenegado(new AccesoDenegadoException(), request).getStatusCode());
    }

    @Test
    void errorInesperadoEs500YNoFiltraElDetalleInterno() {
        ResponseEntity<ApiError> r = handler.inesperado(new RuntimeException("password=1234 en la BD"), request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, r.getStatusCode());
        assertTrue(r.getBody().mensaje().contains("error inesperado"));
        assertTrue(!r.getBody().mensaje().contains("password"));
    }
}

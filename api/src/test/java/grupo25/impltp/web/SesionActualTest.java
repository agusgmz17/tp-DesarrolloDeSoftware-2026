package grupo25.impltp.web;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SesionActualTest {

    @Test
    void sinSesionNoHayRol() {
        assertTrue(SesionActual.rol(null).isEmpty());
        assertTrue(SesionActual.rol(new MockHttpSession()).isEmpty());
    }

    @Test
    void consultorQuedaRegistrado() {
        MockHttpSession session = new MockHttpSession();
        SesionActual.iniciarConsultor(session, "CONSULTOR");

        assertEquals(RolSesion.CONSULTOR, SesionActual.rol(session).orElseThrow());
        assertEquals("CONSULTOR", SesionActual.usuario(session).orElseThrow());
    }

    @Test
    void candidatoReemplazaAlConsultorEnLaMismaSesion() {
        MockHttpSession session = new MockHttpSession();
        SesionActual.iniciarConsultor(session, "CONSULTOR");
        SesionActual.iniciarCandidato(session, 9L);

        assertEquals(RolSesion.CANDIDATO, SesionActual.rol(session).orElseThrow());
        assertEquals(9L, SesionActual.idCuestionario(session).orElseThrow());
        assertTrue(SesionActual.usuario(session).isEmpty());
    }

    @Test
    void consultorLimpiaElCuestionarioDeUnCandidatoPrevio() {
        MockHttpSession session = new MockHttpSession();
        SesionActual.iniciarCandidato(session, 9L);
        SesionActual.iniciarConsultor(session, "CONSULTOR");

        assertTrue(SesionActual.idCuestionario(session).isEmpty());
    }

    @Test
    void cerrarInvalidaLaSesion() {
        MockHttpSession session = new MockHttpSession();
        SesionActual.iniciarConsultor(session, "CONSULTOR");
        SesionActual.cerrar(session);

        assertTrue(session.isInvalid());
    }
}

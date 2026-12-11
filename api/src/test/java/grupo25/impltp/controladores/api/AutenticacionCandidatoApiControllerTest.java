package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.LoginCandidatoDTO;
import grupo25.impltp.dto.SesionDTO;
import grupo25.impltp.entidades.Cuestionario;
import grupo25.impltp.gestores.GestorCuestionarios;
import grupo25.impltp.web.NoAutenticadoException;
import grupo25.impltp.web.RolSesion;
import grupo25.impltp.web.SesionActual;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AutenticacionCandidatoApiControllerTest {

    private static final String MENSAJE =
            "Los datos ingresados no son válidos o no existe un cuestionario para el Candidato.";

    @Mock
    private GestorCuestionarios gestor;

    private MockHttpSession session;
    private MockHttpServletRequest request;

    private AutenticacionCandidatoApiController controlador() {
        session = new MockHttpSession();
        request = new MockHttpServletRequest();
        request.setSession(session);
        return new AutenticacionCandidatoApiController(gestor);
    }

    @Test
    void ingresoCorrectoAbreSesionDeCandidatoConElCuestionario() {
        Cuestionario cuestionario = new Cuestionario();
        cuestionario.setId(42L);
        when(gestor.validarIngresoCandidato("DNI", "18444555", "ABCD2345")).thenReturn(cuestionario);

        SesionDTO respuesta = controlador()
                .loginCandidato(new LoginCandidatoDTO(" DNI", "18444555 ", "ABCD2345"), request);

        assertTrue(respuesta.autenticado());
        assertEquals("CANDIDATO", respuesta.rol());
        assertNull(respuesta.usuario());
        assertEquals(RolSesion.CANDIDATO, SesionActual.rol(session).orElseThrow());
        assertEquals(42L, SesionActual.idCuestionario(session).orElseThrow());
        assertEquals(42L, session.getAttribute("idCuestionarioActual"));
    }

    @Test
    void datosInvalidosDan401ConElMensajeDelGestorYNoAbrenSesion() {
        when(gestor.validarIngresoCandidato("DNI", "1", "MALA")).thenThrow(new IllegalArgumentException(MENSAJE));
        AutenticacionCandidatoApiController controlador = controlador();

        NoAutenticadoException ex = assertThrows(NoAutenticadoException.class,
                () -> controlador.loginCandidato(new LoginCandidatoDTO("DNI", "1", "MALA"), request));

        assertEquals(MENSAJE, ex.getMessage());
        assertTrue(SesionActual.rol(session).isEmpty());
    }

    @Test
    void cuestionarioVencidoPropagaElErrorDeEstadoSinAbrirSesion() {
        when(gestor.validarIngresoCandidato("DNI", "1", "CLAVE123"))
                .thenThrow(new IllegalStateException("Se superó la cantidad máxima de accesos permitidos (3)."));
        AutenticacionCandidatoApiController controlador = controlador();

        assertThrows(IllegalStateException.class,
                () -> controlador.loginCandidato(new LoginCandidatoDTO("DNI", "1", "CLAVE123"), request));

        assertTrue(SesionActual.rol(session).isEmpty());
    }
}

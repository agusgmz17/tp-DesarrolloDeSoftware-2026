package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.LoginConsultorDTO;
import grupo25.impltp.dto.SesionDTO;
import grupo25.impltp.gestores.GestorAutenticacion;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AutenticacionApiControllerTest {

    @Mock
    private GestorAutenticacion gestor;

    @Test
    void loginCorrectoNormalizaElUsuarioYAbreSesionDeConsultor() {
        when(gestor.autenticarUsuario("CONSULTOR", "1234")).thenReturn(true);
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpSession session = new MockHttpSession();
        request.setSession(session);

        SesionDTO respuesta = new AutenticacionApiController(gestor)
                .loginConsultor(new LoginConsultorDTO(" consultor", "1234"), request);

        assertTrue(respuesta.autenticado());
        assertEquals("CONSULTOR", respuesta.rol());
        assertEquals("CONSULTOR", respuesta.usuario());
        assertEquals(RolSesion.CONSULTOR, SesionActual.rol(session).orElseThrow());
        assertEquals("CONSULTOR", SesionActual.usuario(session).orElseThrow());
    }

    @Test
    void credencialesInvalidasDan401ConElMensajeDelCasoDeUsoYNoAbrenSesion() {
        when(gestor.autenticarUsuario("CONSULTOR", "mala")).thenReturn(false);
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpSession session = new MockHttpSession();
        request.setSession(session);

        NoAutenticadoException ex = assertThrows(NoAutenticadoException.class,
                () -> new AutenticacionApiController(gestor)
                        .loginConsultor(new LoginConsultorDTO("consultor", "mala"), request));

        assertEquals("El usuario o la contraseña no son válidos", ex.getMessage());
        assertTrue(SesionActual.rol(session).isEmpty());
    }
}

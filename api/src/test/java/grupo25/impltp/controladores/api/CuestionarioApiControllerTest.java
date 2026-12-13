package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.CuestionarioDTO;
import grupo25.impltp.dto.RespuestasBloqueDTO;
import grupo25.impltp.dto.ResultadoBloqueDTO;
import grupo25.impltp.gestores.GestorCuestionarios;
import grupo25.impltp.web.NoAutenticadoException;
import grupo25.impltp.web.SesionActual;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CuestionarioApiControllerTest {

    private static final Long ID = 42L;

    @Mock
    private GestorCuestionarios gestor;

    private MockHttpSession sesionDeCandidato() {
        MockHttpSession session = new MockHttpSession();
        SesionActual.iniciarCandidato(session, ID);
        return session;
    }

    @Test
    void instruccionesUsaElCuestionarioDeLaSesion() {
        CuestionarioDTO dto = new CuestionarioDTO();
        when(gestor.obtenerCuestionarioActivo(ID)).thenReturn(dto);

        assertSame(dto, new CuestionarioApiController(gestor).instrucciones(sesionDeCandidato()));
    }

    @Test
    void iniciarArrancaElCuestionarioYDevuelveElPrimerBloque() {
        CuestionarioDTO bloque = new CuestionarioDTO();
        when(gestor.obtenerBloqueActual(ID)).thenReturn(bloque);

        CuestionarioDTO respuesta = new CuestionarioApiController(gestor).iniciar(sesionDeCandidato());

        verify(gestor).iniciarCuestionario(ID);
        assertSame(bloque, respuesta);
    }

    @Test
    void bloqueActualDelegaEnElGestor() {
        CuestionarioDTO bloque = new CuestionarioDTO();
        when(gestor.obtenerBloqueActual(ID)).thenReturn(bloque);

        assertSame(bloque, new CuestionarioApiController(gestor).bloqueActual(sesionDeCandidato()));
    }

    @Test
    void guardarBloqueIntermedioDevuelveElSiguiente() {
        CuestionarioDTO siguiente = new CuestionarioDTO();
        Map<Long, Long> respuestas = Map.of(1L, 10L);
        when(gestor.guardarRespuestasBloque(ID, 1, respuestas)).thenReturn(false);
        when(gestor.obtenerBloqueActual(ID)).thenReturn(siguiente);

        ResultadoBloqueDTO r = new CuestionarioApiController(gestor)
                .guardarBloque(new RespuestasBloqueDTO(1, respuestas), sesionDeCandidato());

        assertFalse(r.finalizado());
        assertNull(r.mensaje());
        assertSame(siguiente, r.siguiente());
    }

    @Test
    void guardarElUltimoBloqueDevuelveElMensajeDeExito() {
        Map<Long, Long> respuestas = Map.of(1L, 10L);
        when(gestor.guardarRespuestasBloque(ID, 3, respuestas)).thenReturn(true);

        ResultadoBloqueDTO r = new CuestionarioApiController(gestor)
                .guardarBloque(new RespuestasBloqueDTO(3, respuestas), sesionDeCandidato());

        assertTrue(r.finalizado());
        assertEquals("El cuestionario ha sido completado con éxito.", r.mensaje());
        assertNull(r.siguiente());
    }

    @Test
    void sinCuestionarioEnLaSesionNoLlegaAlGestor() {
        assertThrows(NoAutenticadoException.class,
                () -> new CuestionarioApiController(gestor).instrucciones(new MockHttpSession()));
        verifyNoInteractions(gestor);
    }
}

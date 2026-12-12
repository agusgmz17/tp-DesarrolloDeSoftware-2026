package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.BajaPreguntaDTO;
import grupo25.impltp.dto.PreguntaDTO;
import grupo25.impltp.gestores.GestorPreguntas;
import grupo25.impltp.web.NoAutenticadoException;
import grupo25.impltp.web.RecursoNoEncontradoException;
import grupo25.impltp.web.SesionActual;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PreguntasApiControllerTest {

    @Mock
    private GestorPreguntas gestor;

    @Test
    void buscarDelegaEnElGestor() {
        PreguntaDTO dto = new PreguntaDTO();
        dto.setNombre("P1");
        when(gestor.buscarPreguntas("lid", null, null)).thenReturn(List.of(dto));

        List<PreguntaDTO> resultado = new PreguntasApiController(gestor).buscar("lid", null, null);

        assertEquals(List.of(dto), resultado);
    }

    @Test
    void darDeAltaDelegaEnElGestorConElUsuarioDeLaSesion() {
        MockHttpSession session = new MockHttpSession();
        SesionActual.iniciarConsultor(session, "CONSULTOR");
        PreguntaDTO entrada = new PreguntaDTO();
        entrada.setNombre("PREGUNTA 1");
        PreguntaDTO salida = new PreguntaDTO();
        salida.setId(10L);
        salida.setNombre("PREGUNTA 1");
        when(gestor.darAltaPregunta(entrada, "CONSULTOR")).thenReturn(salida);

        PreguntaDTO resultado = new PreguntasApiController(gestor).darDeAlta(entrada, session);

        assertEquals(10L, resultado.getId());
        assertEquals("PREGUNTA 1", resultado.getNombre());
    }

    @Test
    void darDeAltaSinUsuarioEnSesionNoLlegaAlGestor() {
        assertThrows(NoAutenticadoException.class,
                () -> new PreguntasApiController(gestor).darDeAlta(new PreguntaDTO(), new MockHttpSession()));
        verifyNoInteractions(gestor);
    }

    @Test
    void darDeBajaDevuelveElCartelDelCasoDeUso() {
        MockHttpSession session = new MockHttpSession();
        SesionActual.iniciarConsultor(session, "CONSULTOR");
        when(gestor.darBajaPregunta(7L, "CONSULTOR")).thenReturn(Optional.of("P7"));

        BajaPreguntaDTO respuesta = new PreguntasApiController(gestor).darDeBaja(7L, session);

        assertEquals("P7", respuesta.nombre());
        assertEquals("Los datos de la pregunta P7 han sido eliminados del sistema.", respuesta.mensaje());
    }

    @Test
    void darDeBajaDePreguntaInexistenteDa404() {
        MockHttpSession session = new MockHttpSession();
        SesionActual.iniciarConsultor(session, "CONSULTOR");
        when(gestor.darBajaPregunta(99L, "CONSULTOR")).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> new PreguntasApiController(gestor).darDeBaja(99L, session));
    }

    @Test
    void darDeBajaSinUsuarioEnSesionNoLlegaAlGestor() {
        assertThrows(NoAutenticadoException.class,
                () -> new PreguntasApiController(gestor).darDeBaja(1L, new MockHttpSession()));
        verifyNoInteractions(gestor);
    }
}
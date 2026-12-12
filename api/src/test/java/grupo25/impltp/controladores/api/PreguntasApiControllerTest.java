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
    void obtenerPorIdDelegaEnElGestor() {
        PreguntaDTO dto = new PreguntaDTO();
        dto.setId(7L);
        dto.setNombre("P7");
        when(gestor.obtenerPreguntaPorId(7L)).thenReturn(dto);

        PreguntaDTO resultado = new PreguntasApiController(gestor).obtenerPorId(7L);

        assertEquals(7L, resultado.getId());
        assertEquals("P7", resultado.getNombre());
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
    void modificarDelegaEnElGestorConElUsuarioDeLaSesion() {
        MockHttpSession session = new MockHttpSession();
        SesionActual.iniciarConsultor(session, "CONSULTOR");
        PreguntaDTO entrada = new PreguntaDTO();
        entrada.setNombre("PREGUNTA EDITADA");
        PreguntaDTO salida = new PreguntaDTO();
        salida.setId(7L);
        salida.setNombre("PREGUNTA EDITADA");
        when(gestor.modificarPregunta(7L, entrada, "CONSULTOR")).thenReturn(salida);

        PreguntaDTO resultado = new PreguntasApiController(gestor).modificar(7L, entrada, session);

        assertEquals(7L, resultado.getId());
        assertEquals("PREGUNTA EDITADA", resultado.getNombre());
    }

    @Test
    void modificarSinUsuarioEnSesionNoLlegaAlGestor() {
        assertThrows(NoAutenticadoException.class,
                () -> new PreguntasApiController(gestor).modificar(7L, new PreguntaDTO(), new MockHttpSession()));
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
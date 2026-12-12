package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.OpcionDeRespuestaDTO;
import grupo25.impltp.gestores.GestorOpcionesRespuesta;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OpcionDeRespuestaApiControllerTest {

    @Mock
    private GestorOpcionesRespuesta gestor;

    @Test
    void buscarDelegaEnElGestor() {
        OpcionDeRespuestaDTO dto = new OpcionDeRespuestaDTO();
        dto.setNombre("SIEMPRE");
        when(gestor.buscarOpciones("siem")).thenReturn(List.of(dto));

        List<OpcionDeRespuestaDTO> resultado = new OpcionDeRespuestaApiController(gestor).buscar("siem");

        assertEquals(List.of(dto), resultado);
    }

    @Test
    void crearDelegaEnElGestor() {
        OpcionDeRespuestaDTO entrada = new OpcionDeRespuestaDTO();
        entrada.setNombre("SIEMPRE");
        OpcionDeRespuestaDTO creada = new OpcionDeRespuestaDTO();
        creada.setId(1L);
        creada.setNombre("SIEMPRE");

        when(gestor.darAltaOpcion(entrada)).thenReturn(creada);

        OpcionDeRespuestaDTO resultado = new OpcionDeRespuestaApiController(gestor).crear(entrada);

        assertEquals(1L, resultado.getId());
    }
}
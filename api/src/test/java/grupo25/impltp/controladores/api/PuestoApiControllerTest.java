package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.PuestoDTO;
import grupo25.impltp.gestores.GestorDePuestos;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PuestoApiControllerTest {

    @Mock
    private GestorDePuestos gestor;

    @Test
    void listarDelegaEnElGestor() {
        PuestoDTO dto = new PuestoDTO();
        dto.setCodigo("PUE01");
        when(gestor.listarPuestos()).thenReturn(List.of(dto));

        List<PuestoDTO> resultado = new PuestoApiController(gestor).listar();

        assertEquals(List.of(dto), resultado);
    }

    @Test
    void crearDelegaEnElGestor() {
        PuestoDTO entrada = new PuestoDTO();
        entrada.setCodigo("PUE01");
        PuestoDTO creado = new PuestoDTO();
        creado.setId(1L);
        creado.setCodigo("PUE01");

        when(gestor.darAltaPuesto(entrada)).thenReturn(creado);

        PuestoDTO resultado = new PuestoApiController(gestor).crear(entrada);

        assertEquals(1L, resultado.getId());
    }
}
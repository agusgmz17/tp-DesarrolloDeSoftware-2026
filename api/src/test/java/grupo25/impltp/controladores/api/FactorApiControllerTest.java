package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.FactorDTO;
import grupo25.impltp.gestores.GestorFactores;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FactorApiControllerTest {

    @Mock
    private GestorFactores gestor;

    @Test
    void listarDelegaEnElGestor() {
        FactorDTO dto = new FactorDTO();
        dto.setCodigo("FAC01");
        when(gestor.listarFactores(1L)).thenReturn(List.of(dto));

        List<FactorDTO> resultado = new FactorApiController(gestor).listar(1L);

        assertEquals(List.of(dto), resultado);
    }

    @Test
    void crearDelegaEnElGestor() {
        FactorDTO entrada = new FactorDTO();
        entrada.setCodigo("FAC01");
        FactorDTO creado = new FactorDTO();
        creado.setId(1L);
        creado.setCodigo("FAC01");

        when(gestor.darAltaFactor(entrada)).thenReturn(creado);

        FactorDTO resultado = new FactorApiController(gestor).crear(entrada);

        assertEquals(1L, resultado.getId());
    }
}
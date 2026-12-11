package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.CompetenciaDTO;
import grupo25.impltp.gestores.GestorCompetencias;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompetenciaApiControllerTest {

    @Mock
    private GestorCompetencias gestor;

    @Test
    void listarDelegaEnElGestor() {
        CompetenciaDTO dto = new CompetenciaDTO();
        dto.setCodigo("COMP01");
        when(gestor.listarCompetencias()).thenReturn(List.of(dto));

        List<CompetenciaDTO> resultado = new CompetenciaApiController(gestor).listar();

        assertEquals(List.of(dto), resultado);
    }

    @Test
    void crearDelegaEnElGestor() {
        CompetenciaDTO entrada = new CompetenciaDTO();
        entrada.setCodigo("COMP01");
        CompetenciaDTO creada = new CompetenciaDTO();
        creada.setId(1L);
        creada.setCodigo("COMP01");

        when(gestor.darAltaCompetencia(entrada)).thenReturn(creada);

        CompetenciaDTO resultado = new CompetenciaApiController(gestor).crear(entrada);

        assertEquals(1L, resultado.getId());
    }
}
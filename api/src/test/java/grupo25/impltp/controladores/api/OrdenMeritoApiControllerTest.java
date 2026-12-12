package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.EvaluacionResumenDTO;
import grupo25.impltp.dto.PuestoDTO;
import grupo25.impltp.dto.ReporteOrdenMeritoDTO;
import grupo25.impltp.dto.SolicitudOrdenMeritoDTO;
import grupo25.impltp.gestores.GestorOrdenMerito;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrdenMeritoApiControllerTest {

    @Mock
    private GestorOrdenMerito gestor;

    @Test
    void buscarDelegaLosTresCriterios() {
        PuestoDTO dto = new PuestoDTO();
        when(gestor.buscarPuestos("P", "ana", "acme")).thenReturn(List.of(dto));

        assertEquals(List.of(dto), new OrdenMeritoApiController(gestor).buscarPuestos("P", "ana", "acme"));
    }

    @Test
    void evaluacionesDelegaEnElGestor() {
        List<EvaluacionResumenDTO> lista = List.of(new EvaluacionResumenDTO(1L, Instant.now(), 2, 2, true));
        when(gestor.listarEvaluaciones(5L)).thenReturn(lista);

        assertEquals(lista, new OrdenMeritoApiController(gestor).evaluaciones(5L));
    }

    @Test
    void emitirSinCuerpoEquivaleATodas() {
        ReporteOrdenMeritoDTO reporte = new ReporteOrdenMeritoDTO(null, List.of(), Instant.now(), List.of(), List.of(), List.of());
        when(gestor.emitir(5L, null)).thenReturn(reporte);

        assertEquals(reporte, new OrdenMeritoApiController(gestor).emitir(5L, null));
    }

    @Test
    void emitirPasaLasEvaluacionesElegidas() {
        new OrdenMeritoApiController(gestor).emitir(5L, new SolicitudOrdenMeritoDTO(List.of(1L, 2L)));

        verify(gestor).emitir(5L, List.of(1L, 2L));
    }
}

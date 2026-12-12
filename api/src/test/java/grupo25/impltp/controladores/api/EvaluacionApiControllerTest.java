package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.ArchivoExcelDTO;
import grupo25.impltp.dto.ConfirmarEvaluacionDTO;
import grupo25.impltp.dto.ConfirmarEvaluacionDTO.ClaveCandidatoDTO;
import grupo25.impltp.dto.EvaluacionGeneradaDTO;
import grupo25.impltp.dto.SolicitudEvaluacionDTO;
import grupo25.impltp.gestores.GestorEvaluacion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EvaluacionApiControllerTest {

    @Mock
    private GestorEvaluacion gestor;

    @Test
    void validarYClavesDelegan() {
        EvaluacionApiController controlador = new EvaluacionApiController(gestor);
        controlador.validarCandidatos(new SolicitudEvaluacionDTO(null, List.of("1")));
        controlador.claves(new SolicitudEvaluacionDTO(3L, List.of("1", "2")));

        verify(gestor).validarCandidatos(List.of("1"));
        verify(gestor).generarClaves(3L, List.of("1", "2"));
    }

    @Test
    void finalizarDelegaPuestoYClaves() {
        List<ClaveCandidatoDTO> claves = List.of(new ClaveCandidatoDTO("1", "ABCD2345"));
        EvaluacionGeneradaDTO esperado = new EvaluacionGeneradaDTO(5L, List.of());
        when(gestor.generarEvaluacion(3L, claves)).thenReturn(esperado);

        assertEquals(esperado, new EvaluacionApiController(gestor).finalizar(new ConfirmarEvaluacionDTO(3L, claves)));
    }

    @Test
    void exportarDevuelveElArchivoComoAdjunto() {
        byte[] contenido = {1, 2, 3};
        when(gestor.exportarExcel(5L)).thenReturn(new ArchivoExcelDTO("2026-12-11-09-05-Analista.xls", contenido));

        ResponseEntity<byte[]> respuesta = new EvaluacionApiController(gestor).exportar(5L);

        assertArrayEquals(contenido, respuesta.getBody());
        String disposicion = respuesta.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION);
        assertTrue(disposicion.startsWith("attachment"));
        assertTrue(disposicion.contains("2026-12-11-09-05-Analista.xls"));
    }
}

package grupo25.impltp.gestores;

import grupo25.impltp.dao.CandidatosDAO;
import grupo25.impltp.dto.CandidatoDTO;
import grupo25.impltp.dto.ResultadoImportacionDTO;
import grupo25.impltp.entidades.Candidato;
import grupo25.impltp.excepciones.ImportacionInvalidaException;
import grupo25.impltp.servicios.ParserImportacionCandidatos;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorCandidatosTest {

    private static final InputStream ARCHIVO = new ByteArrayInputStream(new byte[0]);

    @Mock
    private CandidatosDAO candidatosDAO;
    @Mock
    private ParserImportacionCandidatos parser;
    @InjectMocks
    private GestorCandidatos gestor;
    @Captor
    private ArgumentCaptor<List<Candidato>> guardados;

    private CandidatoDTO fila(String nro, boolean eliminado) {
        CandidatoDTO dto = new CandidatoDTO();
        dto.setNroCandidato(nro);
        dto.setApellido("Apellido " + nro);
        dto.setNombre("Nombre " + nro);
        dto.setTipoDocumento("DNI");
        dto.setNroDocumento("1000" + nro);
        dto.setGenero("H");
        dto.setEliminado(eliminado);
        return dto;
    }

    private Candidato existente(String nro, boolean eliminado) {
        Candidato c = new Candidato();
        c.setNroCandidato(nro);
        c.setApellido("Viejo");
        c.setEliminado(eliminado);
        return c;
    }

    @Test
    void creaElCandidatoQueNoExiste() {
        when(parser.leer(any())).thenReturn(List.of(fila("010", false)));
        when(candidatosDAO.findAllById(any())).thenReturn(List.of());

        ResultadoImportacionDTO resultado = gestor.importarCandidatos(ARCHIVO);

        assertEquals(new ResultadoImportacionDTO(1, 0, 0), resultado);
        verify(candidatosDAO).saveAll(guardados.capture());
        assertEquals("010", guardados.getValue().get(0).getNroCandidato());
        assertEquals("Apellido 010", guardados.getValue().get(0).getApellido());
        assertFalse(guardados.getValue().get(0).getEliminado());
    }

    @Test
    void actualizaElCandidatoExistente() {
        Candidato actual = existente("001", false);
        when(parser.leer(any())).thenReturn(List.of(fila("001", false)));
        when(candidatosDAO.findAllById(any())).thenReturn(List.of(actual));

        ResultadoImportacionDTO resultado = gestor.importarCandidatos(ARCHIVO);

        assertEquals(new ResultadoImportacionDTO(0, 1, 0), resultado);
        assertEquals("Apellido 001", actual.getApellido());
    }

    @Test
    void reactivaAlCandidatoDadoDeBajaCuandoVuelveEnElArchivo() {
        Candidato dadoDeBaja = existente("004", true);
        when(parser.leer(any())).thenReturn(List.of(fila("004", false)));
        when(candidatosDAO.findAllById(any())).thenReturn(List.of(dadoDeBaja));

        ResultadoImportacionDTO resultado = gestor.importarCandidatos(ARCHIVO);

        assertEquals(new ResultadoImportacionDTO(0, 1, 0), resultado);
        assertFalse(dadoDeBaja.getEliminado());
    }

    @Test
    void daDeBajaAlCandidatoActivo() {
        Candidato activo = existente("002", false);
        when(parser.leer(any())).thenReturn(List.of(fila("002", true)));
        when(candidatosDAO.findAllById(any())).thenReturn(List.of(activo));

        ResultadoImportacionDTO resultado = gestor.importarCandidatos(ARCHIVO);

        assertEquals(new ResultadoImportacionDTO(0, 0, 1), resultado);
        assertTrue(activo.getEliminado());
        assertEquals("Viejo", activo.getApellido()); // la baja no pisa los datos
    }

    @Test
    void noCuentaLaBajaDeUnCandidatoInexistenteNiYaEliminado() {
        when(parser.leer(any())).thenReturn(List.of(fila("999", true), fila("004", true)));
        when(candidatosDAO.findAllById(any())).thenReturn(List.of(existente("004", true)));

        ResultadoImportacionDTO resultado = gestor.importarCandidatos(ARCHIVO);

        assertEquals(new ResultadoImportacionDTO(0, 0, 0), resultado);
    }

    @Test
    void cuentaCadaTipoDeOperacionEnUnMismoArchivo() {
        when(parser.leer(any())).thenReturn(List.of(
                fila("001", false), fila("010", false), fila("011", false), fila("002", true)));
        when(candidatosDAO.findAllById(any())).thenReturn(List.of(existente("001", false), existente("002", false)));

        ResultadoImportacionDTO resultado = gestor.importarCandidatos(ARCHIVO);

        assertEquals(new ResultadoImportacionDTO(2, 1, 1), resultado);
        verify(candidatosDAO).saveAll(guardados.capture());
        assertEquals(4, guardados.getValue().size());
    }

    @Test
    void rechazaUnArchivoSinCandidatosYNoTocaLaBase() {
        when(parser.leer(any())).thenReturn(List.of());

        IllegalArgumentException error =
                assertThrows(IllegalArgumentException.class, () -> gestor.importarCandidatos(ARCHIVO));

        assertEquals("El archivo no contiene candidatos para importar.", error.getMessage());
        verifyNoInteractions(candidatosDAO);
    }

    @Test
    void siElArchivoEsInvalidoNoSeGuardaNada() {
        when(parser.leer(any())).thenThrow(ImportacionInvalidaException.filasInvalidas(List.of("Fila 2: error.")));

        assertThrows(ImportacionInvalidaException.class, () -> gestor.importarCandidatos(ARCHIVO));

        verifyNoInteractions(candidatosDAO);
    }

    @Test
    void buscarNormalizaLosFiltrosYDevuelveDtos() {
        Candidato c = existente("7", false);
        c.setNombre("Ana");
        c.setTipoDocumento("DNI");
        c.setNroDocumento("30111222");
        when(candidatosDAO.buscarPorFiltros("perez", null, null)).thenReturn(List.of(c));

        List<CandidatoDTO> resultado = gestor.buscarCandidatos("  perez ", " ", null);

        assertEquals(1, resultado.size());
        assertEquals("7", resultado.get(0).getNroCandidato());
        assertEquals("30111222", resultado.get(0).getNroDocumento());
    }
}

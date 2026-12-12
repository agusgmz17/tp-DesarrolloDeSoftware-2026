package grupo25.impltp.gestores;

import grupo25.impltp.dao.PreguntasDAO;
import grupo25.impltp.dto.PreguntaDTO;
import grupo25.impltp.entidades.Competencia;
import grupo25.impltp.entidades.Factor;
import grupo25.impltp.entidades.Pregunta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorPreguntasTest {

    @Mock
    private PreguntasDAO preguntasDAO;
    @Mock
    private GestorAuditoria gestorAuditoria;

    private GestorPreguntas gestor;

    @BeforeEach
    void setUp() {
        gestor = new GestorPreguntas(preguntasDAO, gestorAuditoria);
    }

    private Pregunta pregunta(int id, String nombre, boolean eliminada) {
        Competencia competencia = new Competencia();
        competencia.setNombre("Liderazgo");
        Factor factor = new Factor();
        factor.setId(5L);
        factor.setNombre("Gestión del tiempo");
        factor.setCompetencia(competencia);
        Pregunta p = new Pregunta();
        p.setId(id);
        p.setNombre(nombre);
        p.setEnunciado("¿Cómo organiza su agenda?");
        p.setDescripcion("desc");
        p.setFactor(factor);
        p.setEliminado(eliminada);
        return p;
    }

    // ---------- CU020: buscar ----------

    @Test
    void buscarSinCriteriosDevuelveTodasLasActivas() {
        when(preguntasDAO.buscarPorCriterio("", "", ""))
                .thenReturn(List.of(pregunta(1, "P1", false), pregunta(2, "P2", false)));

        List<PreguntaDTO> resultado = gestor.buscarPreguntas(null, "  ", "");

        assertEquals(2, resultado.size());
        assertEquals("P1", resultado.get(0).getNombre());
        assertEquals("P2", resultado.get(1).getNombre());
        verify(preguntasDAO).buscarPorCriterio("", "", "");
    }

    @Test
    void buscarRecortaEspaciosYMapeaALosDTO() {
        when(preguntasDAO.buscarPorCriterio("lider", "", "")).thenReturn(List.of(pregunta(3, "P1", false)));

        List<PreguntaDTO> resultado = gestor.buscarPreguntas("  lider ", null, null);

        assertEquals(1, resultado.size());
        PreguntaDTO dto = resultado.get(0);
        assertEquals(3L, dto.getId());
        assertEquals("P1", dto.getNombre());
        assertEquals("Gestión del tiempo", dto.getNombreFactor());
        assertEquals(5L, dto.getIdFactor());
        assertEquals("Liderazgo", dto.getNombreCompetencia());
    }

    @Test
    void buscarSinCoincidenciasDevuelveListaVacia() {
        when(preguntasDAO.buscarPorCriterio("", "", "xyz")).thenReturn(List.of());

        assertTrue(gestor.buscarPreguntas(null, null, "xyz").isEmpty());
    }

    @Test
    void buscarToleraPreguntaSinFactor() {
        Pregunta sinFactor = pregunta(4, "Huérfana", false);
        sinFactor.setFactor(null);
        when(preguntasDAO.buscarPorCriterio("", "", "huer")).thenReturn(List.of(sinFactor));

        PreguntaDTO dto = gestor.buscarPreguntas(null, null, "huer").get(0);

        assertNull(dto.getNombreFactor());
        assertNull(dto.getNombreCompetencia());
    }

    // ---------- CU023: dar de baja ----------

    @Test
    void darDeBajaMarcaEliminadaYRegistraAuditoria() {
        Pregunta p = pregunta(7, "P7", false);
        when(preguntasDAO.findById(7)).thenReturn(Optional.of(p));

        Optional<String> nombre = gestor.darBajaPregunta(7L, "CONSULTOR");

        assertEquals(Optional.of("P7"), nombre);
        assertTrue(p.getEliminado());
        verify(preguntasDAO).save(p);
        verify(gestorAuditoria).registrarOperacion("CONSULTOR", "BAJA Pregunta", "Pregunta: P7 (ID: 7)");
    }

    @Test
    void darDeBajaPreguntaInexistenteNoHaceNada() {
        when(preguntasDAO.findById(99)).thenReturn(Optional.empty());

        assertTrue(gestor.darBajaPregunta(99L, "CONSULTOR").isEmpty());
        verify(preguntasDAO, never()).save(any());
        verify(gestorAuditoria, never()).registrarOperacion(anyString(), anyString(), anyString());
    }

    @Test
    void darDeBajaPreguntaYaEliminadaSeTrataComoInexistente() {
        when(preguntasDAO.findById(8)).thenReturn(Optional.of(pregunta(8, "P8", true)));

        assertTrue(gestor.darBajaPregunta(8L, "CONSULTOR").isEmpty());
        verify(preguntasDAO, never()).save(any());
        verifyNoInteractions(gestorAuditoria);
    }

    @Test
    void darDeBajaConIdNuloNoHaceNada() {
        assertTrue(gestor.darBajaPregunta(null, "CONSULTOR").isEmpty());
        verifyNoInteractions(preguntasDAO, gestorAuditoria);
    }
}
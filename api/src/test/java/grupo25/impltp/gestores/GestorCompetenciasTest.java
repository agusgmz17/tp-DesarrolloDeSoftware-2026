package grupo25.impltp.gestores;

import grupo25.impltp.dao.CompetenciaDAO;
import grupo25.impltp.dto.CompetenciaDTO;
import grupo25.impltp.entidades.Competencia;
import grupo25.impltp.excepciones.ValidacionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestorCompetenciasTest {

    @Mock
    private CompetenciaDAO competenciaDAO;

    @InjectMocks
    private GestorCompetencias gestorCompetencias;

    @Test
    void darAltaCompetencia_datosValidos_guardaEnMayusculas() {
        CompetenciaDTO entrada = new CompetenciaDTO();
        entrada.setCodigo("comp03");
        entrada.setNombre("trabajo en equipo");
        entrada.setDescripcion("colaboracion efectiva");

        when(competenciaDAO.existsByCodigoIgnoreCaseAndEliminadoFalse("COMP03")).thenReturn(false);
        when(competenciaDAO.existsByNombreIgnoreCaseAndEliminadoFalse("TRABAJO EN EQUIPO")).thenReturn(false);
        when(competenciaDAO.save(any(Competencia.class))).thenAnswer(inv -> {
            Competencia c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });

        CompetenciaDTO resultado = gestorCompetencias.darAltaCompetencia(entrada);

        assertEquals(10L, resultado.getId());
        assertEquals("COMP03", resultado.getCodigo());
        assertEquals("TRABAJO EN EQUIPO", resultado.getNombre());
        assertEquals("COLABORACION EFECTIVA", resultado.getDescripcion());
        verify(competenciaDAO).save(any(Competencia.class));
    }

    @Test
    void darAltaCompetencia_camposVacios_lanzaTodasLasOmisiones() {
        CompetenciaDTO entrada = new CompetenciaDTO();
        entrada.setCodigo("   ");
        entrada.setNombre("");
        entrada.setDescripcion(null);

        ValidacionException ex = assertThrows(
                ValidacionException.class,
                () -> gestorCompetencias.darAltaCompetencia(entrada)
        );

        assertEquals(3, ex.getErrores().size());
        verify(competenciaDAO, never()).save(any());
    }

    @Test
    void darAltaCompetencia_codigoYNombreDuplicados_lanzaExcepcion() {
        CompetenciaDTO entrada = new CompetenciaDTO();
        entrada.setCodigo("COMP01");
        entrada.setNombre("LIDERAZGO");
        entrada.setDescripcion("DESC");

        when(competenciaDAO.existsByCodigoIgnoreCaseAndEliminadoFalse("COMP01")).thenReturn(true);
        when(competenciaDAO.existsByNombreIgnoreCaseAndEliminadoFalse("LIDERAZGO")).thenReturn(true);

        ValidacionException ex = assertThrows(
                ValidacionException.class,
                () -> gestorCompetencias.darAltaCompetencia(entrada)
        );

        assertEquals(2, ex.getErrores().size());
        verify(competenciaDAO, never()).save(any());
    }

    @Test
    void listarCompetencias_retornaSoloActivas() {
        Competencia c = new Competencia();
        c.setId(1L);
        c.setCodigo("COMP01");
        c.setNombre("LIDERAZGO");
        c.setDescripcion("DESC");

        when(competenciaDAO.findByEliminadoFalse()).thenReturn(List.of(c));

        List<CompetenciaDTO> lista = gestorCompetencias.listarCompetencias();

        assertEquals(1, lista.size());
        assertEquals("COMP01", lista.get(0).getCodigo());
    }
}
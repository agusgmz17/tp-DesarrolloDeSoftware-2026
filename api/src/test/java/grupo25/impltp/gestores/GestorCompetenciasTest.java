package grupo25.impltp.gestores;

import grupo25.impltp.dao.CompetenciaDAO;
import grupo25.impltp.dto.CompetenciaDTO;
import grupo25.impltp.entidades.Competencia;
import grupo25.impltp.excepciones.ValidacionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorCompetenciasTest {

    @Mock
    private CompetenciaDAO competenciaDAO;

    private GestorCompetencias gestor;

    @BeforeEach
    void setUp() {
        gestor = new GestorCompetencias(competenciaDAO);
    }

    @Test
    void darAltaCompetenciaGuardaEnMayusculasYDevuelveDTO() {
        CompetenciaDTO entrada = new CompetenciaDTO();
        entrada.setCodigo(" comp01 ");
        entrada.setNombre(" liderazgo ");
        entrada.setDescripcion(" capacidad de guiar equipos ");

        when(competenciaDAO.existsByCodigoIgnoreCaseAndEliminadoFalse("COMP01")).thenReturn(false);
        when(competenciaDAO.existsByNombreIgnoreCaseAndEliminadoFalse("LIDERAZGO")).thenReturn(false);
        when(competenciaDAO.save(any(Competencia.class))).thenAnswer(inv -> {
            Competencia c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });

        CompetenciaDTO creada = gestor.darAltaCompetencia(entrada);

        ArgumentCaptor<Competencia> captor = ArgumentCaptor.forClass(Competencia.class);
        verify(competenciaDAO).save(captor.capture());

        assertEquals(10L, creada.getId());
        assertEquals("COMP01", captor.getValue().getCodigo());
        assertEquals("LIDERAZGO", captor.getValue().getNombre());
        assertEquals("CAPACIDAD DE GUIAR EQUIPOS", captor.getValue().getDescripcion());
        assertFalse(captor.getValue().getEliminado());
    }

    @Test
    void darAltaCompetenciaInformaTodasLasOmisiones() {
        CompetenciaDTO vacio = new CompetenciaDTO();

        ValidacionException ex = assertThrows(ValidacionException.class,
                () -> gestor.darAltaCompetencia(vacio));

        assertEquals(3, ex.getDetalles().size());
        verify(competenciaDAO, never()).save(any());
    }

    @Test
    void darAltaCompetenciaRechazaCodigoDuplicado() {
        CompetenciaDTO dto = new CompetenciaDTO();
        dto.setCodigo("COMP01");
        dto.setNombre("LIDERAZGO");
        dto.setDescripcion("DESC");

        when(competenciaDAO.existsByCodigoIgnoreCaseAndEliminadoFalse("COMP01")).thenReturn(true);
        when(competenciaDAO.existsByNombreIgnoreCaseAndEliminadoFalse("LIDERAZGO")).thenReturn(false);

        assertThrows(IllegalStateException.class, () -> gestor.darAltaCompetencia(dto));
        verify(competenciaDAO, never()).save(any());
    }

    @Test
    void darAltaCompetenciaRechazaNombreDuplicado() {
        CompetenciaDTO dto = new CompetenciaDTO();
        dto.setCodigo("COMP02");
        dto.setNombre("LIDERAZGO");
        dto.setDescripcion("DESC");

        when(competenciaDAO.existsByCodigoIgnoreCaseAndEliminadoFalse("COMP02")).thenReturn(false);
        when(competenciaDAO.existsByNombreIgnoreCaseAndEliminadoFalse("LIDERAZGO")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> gestor.darAltaCompetencia(dto));
        verify(competenciaDAO, never()).save(any());
    }

    @Test
    void listarCompetenciasDevuelveSoloActivas() {
        Competencia c = new Competencia();
        c.setId(1L);
        c.setCodigo("COMP01");
        c.setNombre("LIDERAZGO");
        c.setDescripcion("DESC");
        when(competenciaDAO.findByEliminadoFalse()).thenReturn(List.of(c));

        List<CompetenciaDTO> resultado = gestor.listarCompetencias();

        assertEquals(1, resultado.size());
        assertEquals("COMP01", resultado.get(0).getCodigo());
    }
}
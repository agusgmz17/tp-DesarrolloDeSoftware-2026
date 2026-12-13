package grupo25.impltp.gestores;

import grupo25.impltp.dao.CompetenciaDAO;
import grupo25.impltp.dao.FactorDAO;
import grupo25.impltp.dto.FactorDTO;
import grupo25.impltp.entidades.Competencia;
import grupo25.impltp.entidades.Factor;
import grupo25.impltp.excepciones.ValidacionException;
import grupo25.impltp.web.RecursoNoEncontradoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorFactoresTest {

    @Mock
    private FactorDAO factorDAO;

    @Mock
    private CompetenciaDAO competenciaDAO;

    private GestorFactores gestor;
    private Competencia competenciaActiva;

    @BeforeEach
    void setUp() {
        gestor = new GestorFactores(factorDAO, competenciaDAO);
        competenciaActiva = new Competencia();
        competenciaActiva.setId(1L);
        competenciaActiva.setNombre("LIDERAZGO");
        competenciaActiva.setEliminado(false);
    }

    @Test
    void darAltaFactorGuardaEnMayusculasYDevuelveDTO() {
        FactorDTO entrada = dtoValido();
        entrada.setCodigo(" fac01 ");
        entrada.setNombre(" comunicacion ");
        entrada.setDescripcion(" claridad al transmitir ideas ");

        when(competenciaDAO.findById(1L)).thenReturn(Optional.of(competenciaActiva));
        when(factorDAO.existsByCodigoIgnoreCaseAndEliminadoFalse("FAC01")).thenReturn(false);
        when(factorDAO.existsByNombreIgnoreCaseAndEliminadoFalse("COMUNICACION")).thenReturn(false);
        when(factorDAO.existsByCompetenciaIdAndNroOrdenAndEliminadoFalse(1L, 1)).thenReturn(false);
        when(factorDAO.save(any(Factor.class))).thenAnswer(inv -> {
            Factor f = inv.getArgument(0);
            f.setId(20L);
            return f;
        });

        FactorDTO creado = gestor.darAltaFactor(entrada);

        ArgumentCaptor<Factor> captor = ArgumentCaptor.forClass(Factor.class);
        verify(factorDAO).save(captor.capture());

        assertEquals(20L, creado.getId());
        assertEquals("FAC01", captor.getValue().getCodigo());
        assertEquals("COMUNICACION", captor.getValue().getNombre());
        assertEquals("CLARIDAD AL TRANSMITIR IDEAS", captor.getValue().getDescripcion());
        assertEquals(1, captor.getValue().getNroOrden());
        assertEquals("LIDERAZGO", creado.getNombreCompetencia());
        assertFalse(captor.getValue().getEliminado());
    }

    @Test
    void darAltaFactorInformaTodasLasOmisiones() {
        FactorDTO vacio = new FactorDTO();

        ValidacionException ex = assertThrows(ValidacionException.class,
                () -> gestor.darAltaFactor(vacio));

        assertEquals(5, ex.getDetalles().size());
        verify(factorDAO, never()).save(any());
    }

    @Test
    void darAltaFactorRechazaCompetenciaInexistente() {
        FactorDTO dto = dtoValido();
        when(competenciaDAO.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> gestor.darAltaFactor(dto));
        verify(factorDAO, never()).save(any());
    }

    @Test
    void darAltaFactorRechazaCodigoDuplicado() {
        FactorDTO dto = dtoValido();
        when(competenciaDAO.findById(1L)).thenReturn(Optional.of(competenciaActiva));
        when(factorDAO.existsByCodigoIgnoreCaseAndEliminadoFalse("FAC01")).thenReturn(true);
        when(factorDAO.existsByNombreIgnoreCaseAndEliminadoFalse("COMUNICACION")).thenReturn(false);

        assertThrows(IllegalStateException.class, () -> gestor.darAltaFactor(dto));
        verify(factorDAO, never()).save(any());
    }

    @Test
    void darAltaFactorRechazaNroOrdenDuplicadoEnMismaCompetencia() {
        FactorDTO dto = dtoValido();
        when(competenciaDAO.findById(1L)).thenReturn(Optional.of(competenciaActiva));
        when(factorDAO.existsByCodigoIgnoreCaseAndEliminadoFalse("FAC01")).thenReturn(false);
        when(factorDAO.existsByNombreIgnoreCaseAndEliminadoFalse("COMUNICACION")).thenReturn(false);
        when(factorDAO.existsByCompetenciaIdAndNroOrdenAndEliminadoFalse(1L, 1)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> gestor.darAltaFactor(dto));
        verify(factorDAO, never()).save(any());
    }

    @Test
    void listarFactoresFiltraPorCompetenciaCuandoSeInforma() {
        Factor f = new Factor();
        f.setId(2L);
        f.setCodigo("FAC01");
        f.setNombre("COMUNICACION");
        f.setNroOrden(1);
        f.setCompetencia(competenciaActiva);
        when(factorDAO.findByCompetenciaIdAndEliminadoFalseOrderByNroOrdenAsc(1L)).thenReturn(List.of(f));

        List<FactorDTO> resultado = gestor.listarFactores(1L);

        assertEquals(1, resultado.size());
        assertEquals("FAC01", resultado.get(0).getCodigo());
    }

    private FactorDTO dtoValido() {
        FactorDTO dto = new FactorDTO();
        dto.setIdCompetencia(1L);
        dto.setCodigo("FAC01");
        dto.setNombre("COMUNICACION");
        dto.setDescripcion("DESC");
        dto.setNroOrden(1);
        return dto;
    }
}
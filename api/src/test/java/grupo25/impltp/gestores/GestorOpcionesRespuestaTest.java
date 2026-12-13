package grupo25.impltp.gestores;

import grupo25.impltp.dao.OpcionDeRespuestaDAO;
import grupo25.impltp.dto.OpcionDeRespuestaDTO;
import grupo25.impltp.entidades.OpcionDeRespuesta;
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
class GestorOpcionesRespuestaTest {

    @Mock
    private OpcionDeRespuestaDAO opcionDAO;

    private GestorOpcionesRespuesta gestor;

    @BeforeEach
    void setUp() {
        gestor = new GestorOpcionesRespuesta(opcionDAO);
    }

    @Test
    void darAltaOpcionConstruyeEnMayusculasYGuarda() {
        OpcionDeRespuestaDTO entrada = new OpcionDeRespuestaDTO();
        entrada.setNombre(" siempre ");
        entrada.setDescripcion(" el candidato lo aplica en todas las situaciones ");

        when(opcionDAO.existsByNombreIgnoreCaseAndEliminadoFalse("SIEMPRE")).thenReturn(false);
        when(opcionDAO.save(any(OpcionDeRespuesta.class))).thenAnswer(inv -> {
            OpcionDeRespuesta o = inv.getArgument(0);
            o.setId(15);
            return o;
        });

        OpcionDeRespuestaDTO creada = gestor.darAltaOpcion(entrada);

        ArgumentCaptor<OpcionDeRespuesta> captor = ArgumentCaptor.forClass(OpcionDeRespuesta.class);
        verify(opcionDAO).save(captor.capture());

        assertEquals(15L, creada.getId());
        assertEquals("SIEMPRE", captor.getValue().getNombre());
        assertEquals("EL CANDIDATO LO APLICA EN TODAS LAS SITUACIONES", captor.getValue().getDescripcion());
        assertFalse(captor.getValue().getEliminado());
    }

    @Test
    void darAltaOpcionInformaTodasLasOmisiones() {
        OpcionDeRespuestaDTO vacio = new OpcionDeRespuestaDTO();

        ValidacionException ex = assertThrows(ValidacionException.class,
                () -> gestor.darAltaOpcion(vacio));

        assertEquals(2, ex.getDetalles().size());
        verify(opcionDAO, never()).save(any());
    }

    @Test
    void darAltaOpcionRechazaNombreDuplicado() {
        OpcionDeRespuestaDTO dto = new OpcionDeRespuestaDTO();
        dto.setNombre("SIEMPRE");
        dto.setDescripcion("DESC");

        when(opcionDAO.existsByNombreIgnoreCaseAndEliminadoFalse("SIEMPRE")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> gestor.darAltaOpcion(dto));
        verify(opcionDAO, never()).save(any());
    }

    @Test
    void buscarOpcionesSinFiltroListaTodasLasActivas() {
        OpcionDeRespuesta o = new OpcionDeRespuesta();
        o.setId(1);
        o.setNombre("NUNCA");
        o.setDescripcion("DESC");
        when(opcionDAO.findByEliminadoFalseOrderByNombreAsc()).thenReturn(List.of(o));

        List<OpcionDeRespuestaDTO> resultado = gestor.buscarOpciones("  ");

        assertEquals(1, resultado.size());
        assertEquals("NUNCA", resultado.get(0).getNombre());
    }

    @Test
    void buscarOpcionesConFiltroUsaContainsIgnoreCase() {
        OpcionDeRespuesta o = new OpcionDeRespuesta();
        o.setId(2);
        o.setNombre("SIEMPRE");
        o.setDescripcion("DESC");
        when(opcionDAO.findByEliminadoFalseAndNombreContainingIgnoreCaseOrderByNombreAsc("siem"))
                .thenReturn(List.of(o));

        List<OpcionDeRespuestaDTO> resultado = gestor.buscarOpciones(" siem ");

        assertEquals(1, resultado.size());
        assertEquals("SIEMPRE", resultado.get(0).getNombre());
    }
}
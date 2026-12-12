package grupo25.impltp.gestores;

import grupo25.impltp.dao.CompetenciaDAO;
import grupo25.impltp.dao.EmpresaDAO;
import grupo25.impltp.dao.PuestoDAO;
import grupo25.impltp.dto.PuestoCompetenciaDTO;
import grupo25.impltp.dto.PuestoDTO;
import grupo25.impltp.entidades.Competencia;
import grupo25.impltp.entidades.Empresa;
import grupo25.impltp.entidades.Puesto;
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
class GestorDePuestosTest {

    @Mock
    private PuestoDAO puestoDAO;

    @Mock
    private EmpresaDAO empresaDAO;

    @Mock
    private CompetenciaDAO competenciaDAO;

    private GestorDePuestos gestor;
    private Competencia competenciaActiva;

    @BeforeEach
    void setUp() {
        gestor = new GestorDePuestos(puestoDAO, empresaDAO, competenciaDAO);
        competenciaActiva = new Competencia();
        competenciaActiva.setId(1L);
        competenciaActiva.setNombre("LIDERAZGO");
        competenciaActiva.setEliminado(false);
    }

    @Test
    void darAltaPuestoGuardaEnMayusculasYCreaEmpresaSiNoExiste() {
        PuestoDTO entrada = dtoValido();
        entrada.setCodigo(" pue01 ");
        entrada.setNombrePuesto(" analista sr ");
        entrada.setDescripcion(" desarrollo backend ");
        entrada.setEmpresa(" tech solutions ");

        when(puestoDAO.existsByCodigoIgnoreCaseAndEliminadoFalse("PUE01")).thenReturn(false);
        when(puestoDAO.existsByNombrePuestoIgnoreCaseAndEliminadoFalse("ANALISTA SR")).thenReturn(false);
        when(competenciaDAO.findById(1L)).thenReturn(Optional.of(competenciaActiva));
        when(empresaDAO.findByRazonSocialIgnoreCase("TECH SOLUTIONS")).thenReturn(Optional.empty());
        when(empresaDAO.save(any(Empresa.class))).thenAnswer(inv -> {
            Empresa e = inv.getArgument(0);
            e.setId(5L);
            return e;
        });
        when(puestoDAO.save(any(Puesto.class))).thenAnswer(inv -> {
            Puesto p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });

        PuestoDTO creado = gestor.darAltaPuesto(entrada);

        ArgumentCaptor<Puesto> captor = ArgumentCaptor.forClass(Puesto.class);
        verify(puestoDAO).save(captor.capture());

        assertEquals(10L, creado.getId());
        assertEquals("PUE01", captor.getValue().getCodigo());
        assertEquals("ANALISTA SR", captor.getValue().getNombrePuesto());
        assertEquals("DESARROLLO BACKEND", captor.getValue().getDescripcion());
        assertEquals("TECH SOLUTIONS", creado.getEmpresa());
        assertEquals(1, captor.getValue().getPuestoCompetencias().size());
        assertFalse(captor.getValue().getEliminado());
    }

    @Test
    void darAltaPuestoInformaTodasLasOmisiones() {
        PuestoDTO vacio = new PuestoDTO();

        ValidacionException ex = assertThrows(ValidacionException.class,
                () -> gestor.darAltaPuesto(vacio));

        assertEquals(5, ex.getDetalles().size());
        verify(puestoDAO, never()).save(any());
    }

    @Test
    void darAltaPuestoRechazaCompetenciasRepetidasYPonderacionFueraDeRango() {
        PuestoDTO dto = dtoValido();
        PuestoCompetenciaDTO c1 = new PuestoCompetenciaDTO();
        c1.setIdCompetencia(1L);
        c1.setPonderacionRequerida(11.0);
        PuestoCompetenciaDTO c2 = new PuestoCompetenciaDTO();
        c2.setIdCompetencia(1L);
        c2.setPonderacionRequerida(-1.0);
        dto.setCompetencias(List.of(c1, c2));

        ValidacionException ex = assertThrows(ValidacionException.class,
                () -> gestor.darAltaPuesto(dto));

        assertEquals(2, ex.getDetalles().size());
        verify(puestoDAO, never()).save(any());
    }

    @Test
    void darAltaPuestoRechazaCodigoDuplicado() {
        PuestoDTO dto = dtoValido();
        when(puestoDAO.existsByCodigoIgnoreCaseAndEliminadoFalse("PUE01")).thenReturn(true);
        when(puestoDAO.existsByNombrePuestoIgnoreCaseAndEliminadoFalse("ANALISTA SR")).thenReturn(false);

        assertThrows(IllegalStateException.class, () -> gestor.darAltaPuesto(dto));
        verify(puestoDAO, never()).save(any());
    }

    @Test
    void darAltaPuestoRechazaCompetenciaInexistente() {
        PuestoDTO dto = dtoValido();
        when(puestoDAO.existsByCodigoIgnoreCaseAndEliminadoFalse("PUE01")).thenReturn(false);
        when(puestoDAO.existsByNombrePuestoIgnoreCaseAndEliminadoFalse("ANALISTA SR")).thenReturn(false);
        when(competenciaDAO.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> gestor.darAltaPuesto(dto));
        verify(puestoDAO, never()).save(any());
    }

    @Test
    void listarPuestosDevuelveSoloActivos() {
        Empresa emp = new Empresa();
        emp.setRazonSocial("TECH SOLUTIONS");
        Puesto p = new Puesto();
        p.setId(1L);
        p.setCodigo("PUE01");
        p.setNombrePuesto("ANALISTA SR");
        p.setEmpresa(emp);
        when(puestoDAO.findByEliminadoFalse()).thenReturn(List.of(p));

        List<PuestoDTO> resultado = gestor.listarPuestos();

        assertEquals(1, resultado.size());
        assertEquals("PUE01", resultado.get(0).getCodigo());
        assertEquals("TECH SOLUTIONS", resultado.get(0).getEmpresa());
    }

    private PuestoDTO dtoValido() {
        PuestoCompetenciaDTO pc = new PuestoCompetenciaDTO();
        pc.setIdCompetencia(1L);
        pc.setPonderacionRequerida(8.0);

        PuestoDTO dto = new PuestoDTO();
        dto.setCodigo("PUE01");
        dto.setNombrePuesto("ANALISTA SR");
        dto.setDescripcion("DESARROLLO BACKEND");
        dto.setEmpresa("TECH SOLUTIONS");
        dto.setCompetencias(List.of(pc));
        return dto;
    }
}
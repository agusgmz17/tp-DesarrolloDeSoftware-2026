package grupo25.impltp.gestores;

import grupo25.impltp.dao.EvaluacionDAO;
import grupo25.impltp.dao.PuestoCompetenciaDAO;
import grupo25.impltp.dao.PuestoDAO;
import grupo25.impltp.dto.CandidatoMeritoDTO;
import grupo25.impltp.dto.EvaluacionResumenDTO;
import grupo25.impltp.dto.PuestoDTO;
import grupo25.impltp.dto.ReporteOrdenMeritoDTO;
import grupo25.impltp.entidades.Candidato;
import grupo25.impltp.entidades.Competencia;
import grupo25.impltp.entidades.Cuestionario;
import grupo25.impltp.entidades.Empresa;
import grupo25.impltp.entidades.Evaluacion;
import grupo25.impltp.entidades.Puesto;
import grupo25.impltp.entidades.PuestoCompetencia;
import grupo25.impltp.entidades.ResultadoCompetencia;
import grupo25.impltp.entidades.TipoEstado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorOrdenMeritoTest {

    @Mock
    private PuestoDAO puestoDAO;
    @Mock
    private EvaluacionDAO evaluacionDAO;
    @Mock
    private PuestoCompetenciaDAO puestoCompetenciaDAO;

    @InjectMocks
    private GestorOrdenMerito gestor;

    private Puesto puesto;
    private Competencia liderazgo;
    private Competencia comunicacion;

    @BeforeEach
    void preparar() {
        Empresa empresa = new Empresa();
        empresa.setRazonSocial("ACME");
        puesto = new Puesto();
        puesto.setId(1L);
        puesto.setCodigo("P-1");
        puesto.setNombrePuesto("Analista");
        puesto.setEmpresa(empresa);
        puesto.setEliminado(false);

        liderazgo = competencia(10L, "Liderazgo");
        comunicacion = competencia(11L, "Comunicación");
    }

    // ---------- búsqueda ----------

    @Test
    void buscarSinCriteriosFalla() {
        assertThrows(IllegalArgumentException.class, () -> gestor.buscarPuestos(null, "  ", ""));
        verifyNoInteractions(puestoDAO);
    }

    @Test
    void buscarCuentaCandidatosYEvaluacionesCompletas() {
        Evaluacion completa = evaluacion(1L,
                cuestionario("A", "Ana", TipoEstado.COMPLETO, 8.0),
                cuestionario("B", "Beto", TipoEstado.COMPLETO, 7.0));
        Evaluacion mixta = evaluacion(2L,
                cuestionario("C", "Cami", TipoEstado.COMPLETO, 9.0),
                cuestionario("D", "Dani", TipoEstado.EN_PROCESO, null));
        when(puestoDAO.buscarPorCriterio("P-1", null, null)).thenReturn(List.of(puesto));
        when(evaluacionDAO.findByPuestoId(1L)).thenReturn(List.of(completa, mixta));

        List<PuestoDTO> resultado = gestor.buscarPuestos(" P-1 ", null, null);

        assertEquals(1, resultado.size());
        assertEquals(4, resultado.get(0).getCantidadCandidatos());
        assertEquals(1, resultado.get(0).getEvaluacionesCompletas());
        assertEquals("ACME", resultado.get(0).getEmpresa());
    }

    @Test
    void evaluacionSinCuestionariosNoSeCuentaComoCompleta() {
        when(puestoDAO.buscarPorCriterio(null, "ana", null)).thenReturn(List.of(puesto));
        when(evaluacionDAO.findByPuestoId(1L)).thenReturn(List.of(evaluacion(1L)));

        assertEquals(0, gestor.buscarPuestos(null, "ana", null).get(0).getEvaluacionesCompletas());
    }

    // ---------- evaluaciones del puesto ----------

    @Test
    void listarEvaluacionesResumeCadaUna() {
        when(puestoDAO.findById(1L)).thenReturn(Optional.of(puesto));
        when(evaluacionDAO.findByPuestoId(1L)).thenReturn(List.of(
                evaluacion(5L, cuestionario("A", "Ana", TipoEstado.COMPLETO, 8.0)),
                evaluacion(6L, cuestionario("B", "Beto", TipoEstado.COMPLETO, 7.0),
                        cuestionario("C", "Cami", TipoEstado.INCOMPLETO, null))));

        List<EvaluacionResumenDTO> lista = gestor.listarEvaluaciones(1L);

        assertEquals(2, lista.size());
        assertTrue(lista.get(0).completa());
        assertEquals(1, lista.get(1).cuestionariosCompletos());
        assertEquals(2, lista.get(1).cantidadCandidatos());
        assertEquals(false, lista.get(1).completa());
    }

    @Test
    void puestoSinEvaluacionesEsConflicto() {
        when(puestoDAO.findById(1L)).thenReturn(Optional.of(puesto));
        when(evaluacionDAO.findByPuestoId(1L)).thenReturn(List.of());

        IllegalStateException e = assertThrows(IllegalStateException.class, () -> gestor.listarEvaluaciones(1L));
        assertEquals("El puesto seleccionado no posee evaluaciones", e.getMessage());
        assertThrows(IllegalStateException.class, () -> gestor.emitir(1L, null));
    }

    @Test
    void puestoInexistenteOEliminadoFalla() {
        when(puestoDAO.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> gestor.listarEvaluaciones(1L));

        puesto.setEliminado(true);
        when(puestoDAO.findById(2L)).thenReturn(Optional.of(puesto));
        assertThrows(IllegalArgumentException.class, () -> gestor.emitir(2L, null));
    }

    // ---------- emisión ----------

    @Test
    void ordenaAprobadosPorPuntajeYSeparaLosQueNoAlcanzaronLaPonderacionDeAlgunaCompetencia() {
        Cuestionario alto = completo("A", "Ana", 8.5, 9.0, 8.0);
        Cuestionario medio = completo("B", "Beto", 7.0, 7.0, 7.0);
        // Promedio alto (8.0) pero Comunicación (5.0) por debajo del mínimo (6.0): NO aprueba.
        Cuestionario desparejo = completo("C", "Cami", 8.0, 11.0, 5.0);
        Cuestionario bajo = completo("D", "Dani", 5.0, 5.5, 4.5);
        mockPuestoConEvaluaciones(evaluacion(1L, medio, desparejo, alto, bajo));
        mockRequisitos(6.0, 6.0);

        ReporteOrdenMeritoDTO reporte = gestor.emitir(1L, null);

        assertEquals(List.of("A", "B"), nrosDoc(reporte.aprobados()));
        assertEquals(List.of("C", "D"), nrosDoc(reporte.noAlcanzaron()));
        assertEquals(List.of("Comunicación"), reporte.noAlcanzaron().get(0).competenciasNoAlcanzadas());
        assertEquals(List.of("Liderazgo", "Comunicación"), reporte.noAlcanzaron().get(1).competenciasNoAlcanzadas());
        assertTrue(reporte.restoPorEstado().isEmpty());
        assertEquals("ACME", reporte.puesto().getEmpresa());
    }

    @Test
    void exigeLaPonderacionDeCadaCompetenciaDelPuesto() {
        // Sin resultado para "Comunicación": no la alcanzó.
        Cuestionario sinResultado = cuestionario("A", "Ana", TipoEstado.COMPLETO, 9.0);
        agregarResultado(sinResultado, liderazgo, 9.0);
        mockPuestoConEvaluaciones(evaluacion(1L, sinResultado));
        mockRequisitos(6.0, 6.0);

        ReporteOrdenMeritoDTO reporte = gestor.emitir(1L, null);

        assertTrue(reporte.aprobados().isEmpty());
        assertEquals(List.of("Comunicación"), reporte.noAlcanzaron().get(0).competenciasNoAlcanzadas());
    }

    @Test
    void ponderacionExactaAlcanzaElMinimo() {
        mockPuestoConEvaluaciones(evaluacion(1L, completo("A", "Ana", 6.0, 6.0, 6.0)));
        mockRequisitos(6.0, 6.0);

        assertEquals(1, gestor.emitir(1L, null).aprobados().size());
    }

    @Test
    void agrupaPorEstadoLosCuestionariosNoCompletosYNoMuestraPuntaje() {
        Cuestionario enProceso = cuestionario("A", "Ana", TipoEstado.EN_PROCESO, 3.0);
        Cuestionario incompleto = cuestionario("B", "Beto", TipoEstado.INCOMPLETO, null);
        Cuestionario sinContestar = cuestionario("C", "Cami", TipoEstado.SIN_CONTESTAR, null);
        Cuestionario otroIncompleto = cuestionario("D", "Dani", TipoEstado.INCOMPLETO, null);
        mockPuestoConEvaluaciones(evaluacion(1L, sinContestar, otroIncompleto, enProceso, incompleto));
        mockRequisitos(6.0, 6.0);

        ReporteOrdenMeritoDTO reporte = gestor.emitir(1L, List.of());

        assertTrue(reporte.aprobados().isEmpty());
        assertEquals(List.of("EN_PROCESO", "INCOMPLETO", "SIN_CONTESTAR"),
                reporte.restoPorEstado().stream().map(g -> g.estado()).toList());
        assertEquals(List.of("B", "D"), nrosDoc(reporte.restoPorEstado().get(1).candidatos()));
        // observación (1): solo los completos muestran puntaje, aunque la entidad tenga uno parcial
        assertNull(reporte.restoPorEstado().get(0).candidatos().get(0).puntajeObtenido());
    }

    @Test
    void informaLosDatosAdicionalesDelCuestionario() {
        Cuestionario q = completo("A", "Ana", 8.0, 8.0, 8.0);
        q.setFechaInicio(new Date(1_000_000L));
        q.setFechaFin(new Date(2_000_000L));
        q.setCantidadAccesos(3);
        mockPuestoConEvaluaciones(evaluacion(1L, q));
        mockRequisitos(6.0, 6.0);

        CandidatoMeritoDTO dto = gestor.emitir(1L, null).aprobados().get(0);

        assertEquals(new Date(1_000_000L).toInstant(), dto.fechaInicio());
        assertEquals(new Date(2_000_000L).toInstant(), dto.fechaFin());
        assertEquals(3, dto.cantidadAccesos());
        assertEquals(8.0, dto.puntajeObtenido());
        assertEquals("COMPLETO", dto.estadoCuestionario());
    }

    @Test
    void soloConsideraLasEvaluacionesElegidas() {
        Evaluacion e1 = evaluacion(1L, completo("A", "Ana", 8.0, 8.0, 8.0));
        Evaluacion e2 = evaluacion(2L, completo("B", "Beto", 9.0, 9.0, 9.0));
        mockPuestoConEvaluaciones(e1, e2);
        mockRequisitos(6.0, 6.0);

        ReporteOrdenMeritoDTO reporte = gestor.emitir(1L, List.of(2L));

        assertEquals(List.of("B"), nrosDoc(reporte.aprobados()));
        assertEquals(List.of(2L), reporte.evaluaciones());
    }

    @Test
    void todasIncluyeTodasLasEvaluacionesDelPuesto() {
        mockPuestoConEvaluaciones(
                evaluacion(1L, completo("A", "Ana", 8.0, 8.0, 8.0)),
                evaluacion(2L, completo("B", "Beto", 9.0, 9.0, 9.0)));
        mockRequisitos(6.0, 6.0);

        ReporteOrdenMeritoDTO reporte = gestor.emitir(1L, null);

        assertEquals(List.of(1L, 2L), reporte.evaluaciones());
        assertEquals(List.of("B", "A"), nrosDoc(reporte.aprobados()));
    }

    @Test
    void rechazaEvaluacionesDeOtroPuesto() {
        mockPuestoConEvaluaciones(evaluacion(1L, completo("A", "Ana", 8.0, 8.0, 8.0)));

        assertThrows(IllegalArgumentException.class, () -> gestor.emitir(1L, List.of(1L, 99L)));
    }

    @Test
    void sinRequisitosDeCompetenciaTodosLosCompletosAprueban() {
        mockPuestoConEvaluaciones(evaluacion(1L, completo("A", "Ana", 2.0, 2.0, 2.0)));
        when(puestoCompetenciaDAO.findByPuestoId(1L)).thenReturn(List.of());

        assertEquals(1, gestor.emitir(1L, null).aprobados().size());
    }

    // ---------- auxiliares ----------

    private void mockPuestoConEvaluaciones(Evaluacion... evaluaciones) {
        when(puestoDAO.findById(1L)).thenReturn(Optional.of(puesto));
        when(evaluacionDAO.findByPuestoId(1L)).thenReturn(List.of(evaluaciones));
    }

    private void mockRequisitos(double minLiderazgo, double minComunicacion) {
        when(puestoCompetenciaDAO.findByPuestoId(1L)).thenReturn(List.of(
                requisito(liderazgo, minLiderazgo), requisito(comunicacion, minComunicacion)));
    }

    private static Competencia competencia(Long id, String nombre) {
        Competencia c = new Competencia();
        c.setId(id);
        c.setNombre(nombre);
        return c;
    }

    private PuestoCompetencia requisito(Competencia c, double minimo) {
        PuestoCompetencia pc = new PuestoCompetencia();
        pc.setPuesto(puesto);
        pc.setCompetencia(c);
        pc.setPonderacionRequerida(minimo);
        return pc;
    }

    /** nroDocumento = nro, apellido = nro: se usa el apellido para ordenar alfabéticamente. */
    private static Cuestionario cuestionario(String nro, String nombre, TipoEstado estado, Double puntaje) {
        Candidato cand = new Candidato();
        cand.setNroCandidato(nro);
        cand.setNroDocumento(nro);
        cand.setTipoDocumento("DNI");
        cand.setApellido(nro);
        cand.setNombre(nombre);
        Cuestionario q = new Cuestionario();
        q.setCandidato(cand);
        q.setEstado(estado);
        q.setPuntajeObtenido(puntaje);
        return q;
    }

    private Cuestionario completo(String nro, String nombre, double general, double lider, double comun) {
        Cuestionario q = cuestionario(nro, nombre, TipoEstado.COMPLETO, general);
        agregarResultado(q, liderazgo, lider);
        agregarResultado(q, comunicacion, comun);
        return q;
    }

    private static void agregarResultado(Cuestionario q, Competencia c, double puntaje) {
        ResultadoCompetencia r = new ResultadoCompetencia();
        r.setCuestionario(q);
        r.setCompetencia(c);
        r.setPuntajeObtenido(puntaje);
        q.getResultadosCompetencia().add(r);
    }

    private static Evaluacion evaluacion(Long id, Cuestionario... cuestionarios) {
        Evaluacion ev = new Evaluacion();
        ev.setId(id);
        ev.setFechaCreacion(new Date());
        for (Cuestionario q : cuestionarios) {
            q.setEvaluacion(ev);
            ev.getCuestionarios().add(q);
        }
        return ev;
    }

    private static List<String> nrosDoc(List<CandidatoMeritoDTO> lista) {
        return lista.stream().map(CandidatoMeritoDTO::nroDocumento).toList();
    }
}

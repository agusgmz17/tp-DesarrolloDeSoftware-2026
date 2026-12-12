package grupo25.impltp.gestores;

import grupo25.impltp.dao.CuestionarioDAO;
import grupo25.impltp.dao.EvaluacionDAO;
import grupo25.impltp.dao.FactorDAO;
import grupo25.impltp.dao.ItemsRespuestaDAO;
import grupo25.impltp.dao.PreguntasDAO;
import grupo25.impltp.dao.PuestoCompetenciaDAO;
import grupo25.impltp.dao.RespuestaCuestionarioDAO;
import grupo25.impltp.dao.ResultadoCompetenciaDAO;
import grupo25.impltp.dto.CuestionarioDTO;
import grupo25.impltp.entidades.Competencia;
import grupo25.impltp.entidades.Cuestionario;
import grupo25.impltp.entidades.Evaluacion;
import grupo25.impltp.entidades.Factor;
import grupo25.impltp.entidades.OpcionDeRespuesta;
import grupo25.impltp.entidades.ItemsRespuesta;
import grupo25.impltp.entidades.Pregunta;
import grupo25.impltp.entidades.PuestoCompetencia;
import grupo25.impltp.entidades.Puesto;
import grupo25.impltp.entidades.RespuestaCuestionario;
import grupo25.impltp.entidades.ResultadoCompetencia;
import grupo25.impltp.entidades.TipoEstado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorCuestionariosTest {

    private static final long ID_CUESTIONARIO = 1L;

    @Mock private CuestionarioDAO cuestionarioDAO;
    @Mock private PuestoCompetenciaDAO puestoCompetenciaDAO;
    @Mock private FactorDAO factorDAO;
    @Mock private PreguntasDAO preguntasDAO;
    @Mock private ItemsRespuestaDAO itemsRespuestaDAO;
    @Mock private RespuestaCuestionarioDAO respuestaCuestionarioDAO;
    @Mock private ResultadoCompetenciaDAO resultadoCompetenciaDAO;
    @Mock private EvaluacionDAO evaluacionDAO;

    private GestorCuestionarios gestor;

    @BeforeEach
    void setUp() {
        gestor = new GestorCuestionarios(cuestionarioDAO, puestoCompetenciaDAO, factorDAO, preguntasDAO,
                itemsRespuestaDAO, respuestaCuestionarioDAO, resultadoCompetenciaDAO, evaluacionDAO);
    }

    // ---------- helpers ----------

    private Cuestionario cuestionario(TipoEstado estado) {
        Puesto puesto = new Puesto();
        puesto.setNombrePuesto("Analista");
        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setPuesto(puesto);
        Cuestionario c = new Cuestionario();
        c.setId(ID_CUESTIONARIO);
        c.setEstado(estado);
        c.setEvaluacion(evaluacion);
        return c;
    }

    private Pregunta pregunta(int id, String nombre, Competencia competencia) {
        Factor factor = new Factor();
        factor.setCompetencia(competencia);
        Pregunta p = new Pregunta();
        p.setId(id);
        p.setNombre(nombre);
        p.setFactor(factor);
        return p;
    }

    private ItemsRespuesta item(int id, Pregunta pregunta, double ponderacion) {
        ItemsRespuesta i = new ItemsRespuesta();
        i.setId(id);
        i.setPregunta(pregunta);
        i.setPonderacion(ponderacion);
        return i;
    }

    private RespuestaCuestionario respuesta(Cuestionario c, Pregunta p, int bloque) {
        RespuestaCuestionario rc = new RespuestaCuestionario();
        rc.setCuestionario(c);
        rc.setPregunta(p);
        rc.setNumeroBloque(bloque);
        return rc;
    }

    // ---------- cuestionario disponible (estado) ----------

    @Test
    void obtenerCuestionarioActivoDevuelvePuestoYEstado() {
        when(cuestionarioDAO.findById(ID_CUESTIONARIO)).thenReturn(Optional.of(cuestionario(TipoEstado.ACTIVO)));

        CuestionarioDTO dto = gestor.obtenerCuestionarioActivo(ID_CUESTIONARIO);

        assertEquals("Analista", dto.getNombrePuesto());
        assertEquals("ACTIVO", dto.getEstado());
    }

    @Test
    void cuestionarioInexistenteLanzaArgumentoInvalido() {
        when(cuestionarioDAO.findById(ID_CUESTIONARIO)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> gestor.obtenerCuestionarioActivo(ID_CUESTIONARIO));
    }

    @Test
    void cuestionarioYaCompletoNoEstaDisponible() {
        when(cuestionarioDAO.findById(ID_CUESTIONARIO)).thenReturn(Optional.of(cuestionario(TipoEstado.COMPLETO)));

        assertThrows(IllegalStateException.class, () -> gestor.obtenerCuestionarioActivo(ID_CUESTIONARIO));
        assertThrows(IllegalStateException.class, () -> gestor.obtenerBloqueActual(ID_CUESTIONARIO));
        assertThrows(IllegalStateException.class, () -> gestor.guardarRespuestasBloque(ID_CUESTIONARIO, 1, Map.of()));
    }

    // ---------- CU026: bloque actual ----------

    @Test
    void elBloqueActualNoRevelaLaPonderacionDeLasOpciones() {
        Cuestionario c = cuestionario(TipoEstado.EN_PROCESO);
        Competencia comp = new Competencia();
        Pregunta p10 = pregunta(10, "P10", comp);
        RespuestaCuestionario r = respuesta(c, p10, 1);
        OpcionDeRespuesta opcion = new OpcionDeRespuesta();
        opcion.setNombre("Siempre");
        ItemsRespuesta item = item(100, p10, 5.0);
        item.setOpcionDeRespuesta(opcion);
        when(cuestionarioDAO.findById(ID_CUESTIONARIO)).thenReturn(Optional.of(c));
        when(respuestaCuestionarioDAO.findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(ID_CUESTIONARIO))
                .thenReturn(List.of(r));
        when(itemsRespuestaDAO.findByPreguntaIdOrderByOrdenAsc(10)).thenReturn(List.of(item));

        CuestionarioDTO dto = gestor.obtenerBloqueActual(ID_CUESTIONARIO);

        assertEquals(1, dto.getBloqueActual());
        assertEquals(1, dto.getTotalBloques());
        assertEquals("Siempre", dto.getPreguntas().get(0).getRespuestas().get(0).getDescripcion());
        assertNull(dto.getPreguntas().get(0).getRespuestas().get(0).getPonderacion());
    }

    @Test
    void sinPreguntasSorteadasElBloqueNoSePuedeObtener() {
        when(cuestionarioDAO.findById(ID_CUESTIONARIO)).thenReturn(Optional.of(cuestionario(TipoEstado.ACTIVO)));
        when(respuestaCuestionarioDAO.findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(ID_CUESTIONARIO))
                .thenReturn(List.of());

        assertThrows(IllegalStateException.class, () -> gestor.obtenerBloqueActual(ID_CUESTIONARIO));
    }

    // ---------- CU026: guardar bloque ----------

    @Test
    void soloSePuedeResponderElBloquePendiente() {
        Cuestionario c = cuestionario(TipoEstado.EN_PROCESO);
        Competencia comp = new Competencia();
        RespuestaCuestionario b1 = respuesta(c, pregunta(10, "P10", comp), 1);
        RespuestaCuestionario b2 = respuesta(c, pregunta(20, "P20", comp), 2);
        when(cuestionarioDAO.findById(ID_CUESTIONARIO)).thenReturn(Optional.of(c));
        when(respuestaCuestionarioDAO.findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(ID_CUESTIONARIO))
                .thenReturn(List.of(b1, b2));

        // el pendiente es el 1; intentar responder el 2 (saltear) o un bloque inexistente falla
        assertThrows(IllegalArgumentException.class,
                () -> gestor.guardarRespuestasBloque(ID_CUESTIONARIO, 2, Map.of(20L, 200L)));
        assertThrows(IllegalArgumentException.class,
                () -> gestor.guardarRespuestasBloque(ID_CUESTIONARIO, 9, Map.of()));
        verify(respuestaCuestionarioDAO, never()).save(any());
    }

    @Test
    void sinNingunBloquePendienteNoSeAceptanMasRespuestas() {
        Cuestionario c = cuestionario(TipoEstado.EN_PROCESO);
        RespuestaCuestionario ya = respuesta(c, pregunta(10, "P10", new Competencia()), 1);
        ya.setItemSeleccionado(new ItemsRespuesta());
        when(cuestionarioDAO.findById(ID_CUESTIONARIO)).thenReturn(Optional.of(c));
        when(respuestaCuestionarioDAO.findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(ID_CUESTIONARIO))
                .thenReturn(List.of(ya));

        assertThrows(IllegalArgumentException.class,
                () -> gestor.guardarRespuestasBloque(ID_CUESTIONARIO, 1, Map.of(10L, 100L)));
    }

    @Test
    void siFaltanRespuestasSeInformanTodasLasPreguntasSinResponder() {
        Cuestionario c = cuestionario(TipoEstado.EN_PROCESO);
        Competencia comp = new Competencia();
        RespuestaCuestionario r1 = respuesta(c, pregunta(10, "Pregunta A", comp), 1);
        RespuestaCuestionario r2 = respuesta(c, pregunta(11, "Pregunta B", comp), 1);
        when(cuestionarioDAO.findById(ID_CUESTIONARIO)).thenReturn(Optional.of(c));
        when(respuestaCuestionarioDAO.findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(ID_CUESTIONARIO))
                .thenReturn(List.of(r1, r2));
        when(respuestaCuestionarioDAO.findByCuestionarioIdAndNumeroBloqueOrderByIdAsc(ID_CUESTIONARIO, 1))
                .thenReturn(List.of(r1, r2));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> gestor.guardarRespuestasBloque(ID_CUESTIONARIO, 1, null));

        assertTrue(ex.getMessage().contains("Pregunta A"));
        assertTrue(ex.getMessage().contains("Pregunta B"));
        verify(respuestaCuestionarioDAO, never()).save(any());
    }

    @Test
    void unaOpcionQueNoEsDeLaPreguntaSeRechaza() {
        Cuestionario c = cuestionario(TipoEstado.EN_PROCESO);
        Competencia comp = new Competencia();
        Pregunta p10 = pregunta(10, "P10", comp);
        Pregunta otra = pregunta(99, "Otra", comp);
        RespuestaCuestionario r = respuesta(c, p10, 1);
        when(cuestionarioDAO.findById(ID_CUESTIONARIO)).thenReturn(Optional.of(c));
        when(respuestaCuestionarioDAO.findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(ID_CUESTIONARIO))
                .thenReturn(List.of(r));
        when(respuestaCuestionarioDAO.findByCuestionarioIdAndNumeroBloqueOrderByIdAsc(ID_CUESTIONARIO, 1))
                .thenReturn(List.of(r));
        when(itemsRespuestaDAO.findById(500L)).thenReturn(Optional.of(item(500, otra, 5.0)));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> gestor.guardarRespuestasBloque(ID_CUESTIONARIO, 1, Map.of(10L, 500L)));

        assertEquals("Opción de respuesta inválida.", ex.getMessage());
    }

    @Test
    void unaOpcionInexistenteSeRechaza() {
        Cuestionario c = cuestionario(TipoEstado.EN_PROCESO);
        RespuestaCuestionario r = respuesta(c, pregunta(10, "P10", new Competencia()), 1);
        when(cuestionarioDAO.findById(ID_CUESTIONARIO)).thenReturn(Optional.of(c));
        when(respuestaCuestionarioDAO.findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(ID_CUESTIONARIO))
                .thenReturn(List.of(r));
        when(respuestaCuestionarioDAO.findByCuestionarioIdAndNumeroBloqueOrderByIdAsc(ID_CUESTIONARIO, 1))
                .thenReturn(List.of(r));
        when(itemsRespuestaDAO.findById(777L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> gestor.guardarRespuestasBloque(ID_CUESTIONARIO, 1, Map.of(10L, 777L)));
    }

    @Test
    void guardarUnBloqueIntermedioNoFinalizaElCuestionario() {
        Cuestionario c = cuestionario(TipoEstado.EN_PROCESO);
        Competencia comp = new Competencia();
        Pregunta p10 = pregunta(10, "P10", comp);
        RespuestaCuestionario b1 = respuesta(c, p10, 1);
        RespuestaCuestionario b2 = respuesta(c, pregunta(20, "P20", comp), 2);
        List<RespuestaCuestionario> todas = new ArrayList<>(List.of(b1, b2));
        when(cuestionarioDAO.findById(ID_CUESTIONARIO)).thenReturn(Optional.of(c));
        when(respuestaCuestionarioDAO.findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(ID_CUESTIONARIO)).thenReturn(todas);
        when(respuestaCuestionarioDAO.findByCuestionarioIdAndNumeroBloqueOrderByIdAsc(ID_CUESTIONARIO, 1))
                .thenReturn(List.of(b1));
        when(itemsRespuestaDAO.findById(100L)).thenReturn(Optional.of(item(100, p10, 3.0)));

        boolean finalizado = gestor.guardarRespuestasBloque(ID_CUESTIONARIO, 1, Map.of(10L, 100L));

        assertFalse(finalizado);
        assertNotNull(b1.getItemSeleccionado());
        assertEquals(TipoEstado.EN_PROCESO, c.getEstado());
        verify(respuestaCuestionarioDAO).save(b1);
        verify(resultadoCompetenciaDAO, never()).save(any());
    }

    @Test
    void guardarElUltimoBloqueCalculaResultadosYCompletaElCuestionario() {
        Cuestionario c = cuestionario(TipoEstado.EN_PROCESO);
        Competencia comp = new Competencia();
        Pregunta p10 = pregunta(10, "P10", comp);
        Pregunta p11 = pregunta(11, "P11", comp);
        RespuestaCuestionario r1 = respuesta(c, p10, 1);
        RespuestaCuestionario r2 = respuesta(c, p11, 1);
        when(cuestionarioDAO.findById(ID_CUESTIONARIO)).thenReturn(Optional.of(c));
        when(respuestaCuestionarioDAO.findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(ID_CUESTIONARIO))
                .thenReturn(List.of(r1, r2));
        when(respuestaCuestionarioDAO.findByCuestionarioIdAndNumeroBloqueOrderByIdAsc(ID_CUESTIONARIO, 1))
                .thenReturn(List.of(r1, r2));
        when(itemsRespuestaDAO.findById(100L)).thenReturn(Optional.of(item(100, p10, 3.0)));
        when(itemsRespuestaDAO.findById(110L)).thenReturn(Optional.of(item(110, p11, 5.0)));

        boolean finalizado = gestor.guardarRespuestasBloque(ID_CUESTIONARIO, 1, Map.of(10L, 100L, 11L, 110L));

        assertTrue(finalizado);
        assertEquals(TipoEstado.COMPLETO, c.getEstado());
        assertEquals(4.0, c.getPuntajeObtenido());
        assertNotNull(c.getFechaFin());
        ArgumentCaptor<ResultadoCompetencia> captor = ArgumentCaptor.forClass(ResultadoCompetencia.class);
        verify(resultadoCompetenciaDAO).save(captor.capture());
        assertEquals(4.0, captor.getValue().getPuntajeObtenido());
        assertEquals(comp, captor.getValue().getCompetencia());
        verify(cuestionarioDAO).save(c);
    }

    // ---------- ingreso del candidato: precondiciones ----------

    @Test
    void ingresoCorrectoIncrementaLosAccesos() {
        Cuestionario c = cuestionario(TipoEstado.EN_PROCESO);
        c.setFechaInicio(new Date());
        c.setCantidadAccesos(1);
        when(cuestionarioDAO.findFirstByCandidatoTipoDocumentoAndCandidatoNroDocumentoAndClaveIngresoAndEstadoIn(
                any(), any(), any(), any())).thenReturn(Optional.of(c));
        when(cuestionarioDAO.save(c)).thenReturn(c);

        Cuestionario resultado = gestor.validarIngresoCandidato("DNI", "1", "CLAVE123");

        assertEquals(2, resultado.getCantidadAccesos());
    }

    @Test
    void datosInexistentesLanzanArgumentoInvalido() {
        when(cuestionarioDAO.findFirstByCandidatoTipoDocumentoAndCandidatoNroDocumentoAndClaveIngresoAndEstadoIn(
                any(), any(), any(), any())).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> gestor.validarIngresoCandidato("DNI", "1", "MALA"));
    }

    @Test
    void superarLosAccesosMaximosPasaAIncompletoYRechaza() {
        Cuestionario c = cuestionario(TipoEstado.EN_PROCESO);
        c.setCantidadAccesos(5);
        when(cuestionarioDAO.findFirstByCandidatoTipoDocumentoAndCandidatoNroDocumentoAndClaveIngresoAndEstadoIn(
                any(), any(), any(), any())).thenReturn(Optional.of(c));

        assertThrows(IllegalStateException.class, () -> gestor.validarIngresoCandidato("DNI", "1", "CLAVE123"));

        assertEquals(TipoEstado.INCOMPLETO, c.getEstado());
        verify(cuestionarioDAO).save(c);
    }

    @Test
    void activoVencidoPasaASinContestar() {
        Cuestionario c = cuestionario(TipoEstado.ACTIVO);
        c.setCantidadAccesos(0);
        c.setFechaCreacion(new Date(System.currentTimeMillis() - 20L * 24 * 60 * 60 * 1000));
        when(cuestionarioDAO.findFirstByCandidatoTipoDocumentoAndCandidatoNroDocumentoAndClaveIngresoAndEstadoIn(
                any(), any(), any(), any())).thenReturn(Optional.of(c));

        assertThrows(IllegalStateException.class, () -> gestor.validarIngresoCandidato("DNI", "1", "CLAVE123"));

        assertEquals(TipoEstado.SIN_CONTESTAR, c.getEstado());
    }

    @Test
    void enProcesoFueraDeTiempoPasaAIncompleto() {
        Cuestionario c = cuestionario(TipoEstado.EN_PROCESO);
        c.setCantidadAccesos(1);
        c.setFechaInicio(new Date(System.currentTimeMillis() - 30L * 60 * 60 * 1000));
        when(cuestionarioDAO.findFirstByCandidatoTipoDocumentoAndCandidatoNroDocumentoAndClaveIngresoAndEstadoIn(
                any(), any(), any(), any())).thenReturn(Optional.of(c));

        assertThrows(IllegalStateException.class, () -> gestor.validarIngresoCandidato("DNI", "1", "CLAVE123"));

        assertEquals(TipoEstado.INCOMPLETO, c.getEstado());
    }

    // ---------- iniciar: mismo modelo de preguntas por evaluación (CU025 / CU026) ----------

    private Pregunta preguntaDeFactor(int id, Factor factor) {
        Pregunta p = new Pregunta();
        p.setId(id);
        p.setNombre("P" + id);
        p.setFactor(factor);
        return p;
    }

    private List<RespuestaCuestionario> guardadas() {
        ArgumentCaptor<RespuestaCuestionario> captor = ArgumentCaptor.forClass(RespuestaCuestionario.class);
        verify(respuestaCuestionarioDAO, org.mockito.Mockito.atLeast(0)).save(captor.capture());
        return captor.getAllValues();
    }

    @Test
    void elPrimerCandidatoDeLaEvaluacionSortea2PreguntasPorFactorYLasDivideEnBloques() {
        Cuestionario c = cuestionario(TipoEstado.ACTIVO);
        c.getEvaluacion().setId(5L);
        c.getEvaluacion().getPuesto().setId(7L);
        Competencia competencia = new Competencia();
        competencia.setId(10L);
        PuestoCompetencia pc = new PuestoCompetencia();
        pc.setCompetencia(competencia);
        Factor f1 = new Factor();
        f1.setId(100L);
        Factor chico = new Factor();   // un solo pregunta: no se sortea
        chico.setId(101L);
        when(cuestionarioDAO.findById(ID_CUESTIONARIO)).thenReturn(Optional.of(c));
        when(respuestaCuestionarioDAO.findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(ID_CUESTIONARIO)).thenReturn(List.of());
        when(respuestaCuestionarioDAO.buscarCuestionarioConModelo(5L, ID_CUESTIONARIO)).thenReturn(Optional.empty());
        when(puestoCompetenciaDAO.findByPuestoId(7L)).thenReturn(List.of(pc));
        when(factorDAO.findByCompetenciaIdAndEliminadoFalseOrderByNroOrdenAsc(10L)).thenReturn(List.of(f1, chico));
        when(preguntasDAO.findByFactorIdAndEliminadoFalse(100L)).thenReturn(
                List.of(preguntaDeFactor(1, f1), preguntaDeFactor(2, f1), preguntaDeFactor(3, f1)));
        when(preguntasDAO.findByFactorIdAndEliminadoFalse(101L)).thenReturn(List.of(preguntaDeFactor(4, chico)));

        gestor.iniciarCuestionario(ID_CUESTIONARIO);

        verify(evaluacionDAO).buscarParaActualizar(5L);
        List<RespuestaCuestionario> filas = guardadas();
        assertEquals(2, filas.size());                                        // 2 por factor, el factor chico queda afuera
        assertTrue(filas.stream().allMatch(f -> f.getPregunta().getFactor() == f1));
        assertTrue(filas.stream().allMatch(f -> f.getNumeroBloque() == 1));    // 2 preguntas por bloque
        assertTrue(filas.stream().allMatch(f -> f.getItemSeleccionado() == null));
        assertEquals(TipoEstado.EN_PROCESO, c.getEstado());
        assertNotNull(c.getFechaInicio());
    }

    @Test
    void elSegundoCandidatoDeLaEvaluacionRecibeLasMismasPreguntasYBloques() {
        Cuestionario c = cuestionario(TipoEstado.ACTIVO);
        c.getEvaluacion().setId(5L);
        Cuestionario otro = cuestionario(TipoEstado.EN_PROCESO);
        otro.setId(2L);
        Pregunta p1 = pregunta(1, "P1", null);
        Pregunta p2 = pregunta(2, "P2", null);
        Pregunta p3 = pregunta(3, "P3", null);
        when(cuestionarioDAO.findById(ID_CUESTIONARIO)).thenReturn(Optional.of(c));
        when(respuestaCuestionarioDAO.findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(ID_CUESTIONARIO)).thenReturn(List.of());
        when(respuestaCuestionarioDAO.buscarCuestionarioConModelo(5L, ID_CUESTIONARIO)).thenReturn(Optional.of(2L));
        // el otro candidato ya contestó algo: la copia debe salir con las respuestas en blanco
        RespuestaCuestionario f1 = respuesta(otro, p2, 1);
        f1.setItemSeleccionado(new ItemsRespuesta());
        when(respuestaCuestionarioDAO.findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(2L))
                .thenReturn(List.of(f1, respuesta(otro, p1, 1), respuesta(otro, p3, 2)));

        gestor.iniciarCuestionario(ID_CUESTIONARIO);

        List<RespuestaCuestionario> filas = guardadas();
        assertEquals(List.of(p2, p1, p3), filas.stream().map(RespuestaCuestionario::getPregunta).toList());
        assertEquals(List.of(1, 1, 2), filas.stream().map(RespuestaCuestionario::getNumeroBloque).toList());
        assertTrue(filas.stream().allMatch(f -> f.getCuestionario() == c && f.getItemSeleccionado() == null));
        verify(puestoCompetenciaDAO, never()).findByPuestoId(any());          // no se vuelve a sortear
        verify(preguntasDAO, never()).findByFactorIdAndEliminadoFalse(any());
        assertEquals(TipoEstado.EN_PROCESO, c.getEstado());
    }

    @Test
    void alReingresarNoSeVuelvenAGenerarLasPreguntas() {
        Cuestionario c = cuestionario(TipoEstado.EN_PROCESO);
        c.setFechaInicio(new Date());
        when(cuestionarioDAO.findById(ID_CUESTIONARIO)).thenReturn(Optional.of(c));
        when(respuestaCuestionarioDAO.findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(ID_CUESTIONARIO))
                .thenReturn(List.of(respuesta(c, pregunta(1, "P1", null), 1)));

        gestor.iniciarCuestionario(ID_CUESTIONARIO);

        verify(respuestaCuestionarioDAO, never()).save(any());
        verify(evaluacionDAO, never()).buscarParaActualizar(any());
    }

    @Test
    void siElMismoCandidatoYaGeneroSusPreguntasMientrasEsperabaElBloqueoNoLasDuplica() {
        Cuestionario c = cuestionario(TipoEstado.ACTIVO);
        c.getEvaluacion().setId(5L);
        when(cuestionarioDAO.findById(ID_CUESTIONARIO)).thenReturn(Optional.of(c));
        // primera consulta (antes del bloqueo): vacía; segunda (con el bloqueo tomado): el otro pedido ya las generó
        when(respuestaCuestionarioDAO.findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(ID_CUESTIONARIO))
                .thenReturn(List.of(), List.of(respuesta(c, pregunta(1, "P1", null), 1)));

        gestor.iniciarCuestionario(ID_CUESTIONARIO);

        verify(evaluacionDAO).buscarParaActualizar(5L);
        verify(respuestaCuestionarioDAO, never()).buscarCuestionarioConModelo(any(), any());
        verify(respuestaCuestionarioDAO, never()).save(any());
        verify(puestoCompetenciaDAO, never()).findByPuestoId(any());
        assertEquals(TipoEstado.EN_PROCESO, c.getEstado());
    }

    @Test
    void sinPreguntasSuficientesNoSePuedeIniciar() {
        Cuestionario c = cuestionario(TipoEstado.ACTIVO);
        c.getEvaluacion().setId(5L);
        c.getEvaluacion().getPuesto().setId(7L);
        when(cuestionarioDAO.findById(ID_CUESTIONARIO)).thenReturn(Optional.of(c));
        when(respuestaCuestionarioDAO.findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(ID_CUESTIONARIO)).thenReturn(List.of());
        when(respuestaCuestionarioDAO.buscarCuestionarioConModelo(5L, ID_CUESTIONARIO)).thenReturn(Optional.empty());
        when(puestoCompetenciaDAO.findByPuestoId(7L)).thenReturn(List.of());

        assertThrows(IllegalStateException.class, () -> gestor.iniciarCuestionario(ID_CUESTIONARIO));
        verify(respuestaCuestionarioDAO, never()).save(any());
    }
}

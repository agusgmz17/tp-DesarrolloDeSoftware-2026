package grupo25.impltp.gestores;

import grupo25.impltp.dao.CandidatosDAO;
import grupo25.impltp.dao.CuestionarioDAO;
import grupo25.impltp.dao.EvaluacionDAO;
import grupo25.impltp.dao.FactorDAO;
import grupo25.impltp.dao.PreguntasDAO;
import grupo25.impltp.dao.PuestoCompetenciaDAO;
import grupo25.impltp.dao.PuestoDAO;
import grupo25.impltp.dto.ArchivoExcelDTO;
import grupo25.impltp.dto.CandidatoClaveDTO;
import grupo25.impltp.dto.CandidatoDTO;
import grupo25.impltp.dto.ConfirmarEvaluacionDTO.ClaveCandidatoDTO;
import grupo25.impltp.dto.EvaluacionGeneradaDTO;
import grupo25.impltp.dto.PuestoCompetenciaDTO;
import grupo25.impltp.entidades.Candidato;
import grupo25.impltp.entidades.Competencia;
import grupo25.impltp.entidades.Cuestionario;
import grupo25.impltp.entidades.Empresa;
import grupo25.impltp.entidades.Evaluacion;
import grupo25.impltp.entidades.Factor;
import grupo25.impltp.entidades.Pregunta;
import grupo25.impltp.entidades.Puesto;
import grupo25.impltp.entidades.PuestoCompetencia;
import grupo25.impltp.entidades.TipoEstado;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorEvaluacionTest {

    @Mock private PuestoDAO puestoDAO;
    @Mock private PuestoCompetenciaDAO puestoCompetenciaDAO;
    @Mock private CandidatosDAO candidatosDAO;
    @Mock private EvaluacionDAO evaluacionDAO;
    @Mock private CuestionarioDAO cuestionarioDAO;
    @Mock private FactorDAO factorDAO;
    @Mock private PreguntasDAO preguntasDAO;
    @InjectMocks private GestorEvaluacion gestor;

    private Puesto puesto;
    private Competencia liderazgo;

    @BeforeEach
    void preparar() {
        Empresa empresa = new Empresa();
        empresa.setRazonSocial("ACME");
        puesto = new Puesto();
        puesto.setId(1L);
        puesto.setNombrePuesto("Analista Sr. de Gestión");
        puesto.setEmpresa(empresa);
        puesto.setEliminado(false);
        liderazgo = new Competencia();
        liderazgo.setId(10L);
        liderazgo.setNombre("Liderazgo");
    }

    // ---------- candidatos (4.A, 6.A) ----------

    @Test
    void sinCandidatosSeleccionadosFalla() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> gestor.validarCandidatos(List.of()));
        assertEquals("Se debe seleccionar UNO o MÁS candidatos", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> gestor.validarCandidatos(null));
    }

    @Test
    void candidatoInexistenteOEliminadoFalla() {
        Candidato borrado = candidato("2", "Gómez", "Luis");
        borrado.setEliminado(true);
        when(candidatosDAO.findAllById(List.of("1", "2"))).thenReturn(List.of(candidato("1", "Pérez", "Ana"), borrado));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> gestor.validarCandidatos(List.of("1", "2")));
        assertTrue(e.getMessage().contains("2"));
    }

    @Test
    void candidatosConCuestionarioActivoOEnProcesoSeInformanPorNombre() {
        when(candidatosDAO.findAllById(List.of("1", "2"))).thenReturn(List.of(candidato("1", "Pérez", "Ana"), candidato("2", "Gómez", "Luis")));
        Cuestionario activo = new Cuestionario();
        activo.setCandidato(candidato("2", "Gómez", "Luis"));
        when(cuestionarioDAO.findByCandidatoNroCandidatoInAndEstadoIn(List.of("1", "2"),
                List.of(TipoEstado.ACTIVO, TipoEstado.EN_PROCESO))).thenReturn(List.of(activo));

        IllegalStateException e = assertThrows(IllegalStateException.class, () -> gestor.validarCandidatos(List.of("1", "2")));

        assertTrue(e.getMessage().contains("Gómez Luis (2)"));
        assertFalse(e.getMessage().contains("Pérez"));
    }

    @Test
    void candidatosValidosSeDevuelvenSinRepetidosYEnElOrdenPedido() {
        when(candidatosDAO.findAllById(List.of("2", "1"))).thenReturn(List.of(candidato("1", "Pérez", "Ana"), candidato("2", "Gómez", "Luis")));
        when(cuestionarioDAO.findByCandidatoNroCandidatoInAndEstadoIn(any(), any())).thenReturn(List.of());

        List<CandidatoDTO> lista = gestor.validarCandidatos(List.of("2", "1", "2"));

        assertEquals(List.of("2", "1"), lista.stream().map(CandidatoDTO::getNroCandidato).toList());
    }

    // ---------- puesto y competencias (9, 9.A, 10.A) ----------

    @Test
    void sinPuestoFalla() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> gestor.consultarCompetencias(null));
        assertEquals("Se debe seleccionar una función o puesto", e.getMessage());
    }

    @Test
    void puestoEliminadoOInexistenteFalla() {
        puesto.setEliminado(true);
        when(puestoDAO.findById(1L)).thenReturn(Optional.of(puesto));
        assertThrows(IllegalArgumentException.class, () -> gestor.consultarCompetencias(1L));
        when(puestoDAO.findById(2L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> gestor.consultarCompetencias(2L));
    }

    @Test
    void devuelveLasCompetenciasConSuPonderacion() {
        puestoConCompetencia(liderazgo, 6.5);
        factorConPreguntas(liderazgo, 100L, 2);

        List<PuestoCompetenciaDTO> lista = gestor.consultarCompetencias(1L);

        assertEquals(1, lista.size());
        assertEquals("Liderazgo", lista.get(0).getNombreCompetencia());
        assertEquals(6.5, lista.get(0).getPonderacionRequerida());
    }

    @Test
    void competenciaEsEvaluableSiAlgunFactorTieneDosPreguntas() {
        puestoConCompetencia(liderazgo, 6.0);
        Factor chico = factor(100L);
        Factor grande = factor(101L);
        when(factorDAO.findByCompetenciaIdAndEliminadoFalseOrderByNroOrdenAsc(10L)).thenReturn(List.of(chico, grande));
        when(preguntasDAO.findByFactorIdAndEliminadoFalse(100L)).thenReturn(List.of(new Pregunta()));
        when(preguntasDAO.findByFactorIdAndEliminadoFalse(101L)).thenReturn(List.of(new Pregunta(), new Pregunta(), new Pregunta()));

        assertEquals(1, gestor.consultarCompetencias(1L).size());
    }

    @Test
    void competenciaSinFactorConDosPreguntasImpideEvaluarYSeNombra() {
        puestoConCompetencia(liderazgo, 6.0);
        factorConPreguntas(liderazgo, 100L, 1);

        IllegalStateException e = assertThrows(IllegalStateException.class, () -> gestor.consultarCompetencias(1L));

        assertTrue(e.getMessage().contains("Liderazgo"));
    }

    @Test
    void competenciaSinFactoresImpideEvaluar() {
        puestoConCompetencia(liderazgo, 6.0);
        when(factorDAO.findByCompetenciaIdAndEliminadoFalseOrderByNroOrdenAsc(10L)).thenReturn(List.of());

        assertThrows(IllegalStateException.class, () -> gestor.consultarCompetencias(1L));
    }

    @Test
    void puestoSinCompetenciasNoSePuedeEvaluar() {
        when(puestoDAO.findById(1L)).thenReturn(Optional.of(puesto));
        when(puestoCompetenciaDAO.findByPuestoId(1L)).thenReturn(List.of());

        assertThrows(IllegalStateException.class, () -> gestor.consultarCompetencias(1L));
    }

    // ---------- claves (11) ----------

    @Test
    void generaUnaClaveDeOchoLetrasYDigitosPorCandidatoSinRepetir() {
        candidatosValidos(candidato("1", "Pérez", "Ana"), candidato("2", "Gómez", "Luis"));
        puestoConCompetencia(liderazgo, 6.0);
        factorConPreguntas(liderazgo, 100L, 2);

        List<CandidatoClaveDTO> claves = gestor.generarClaves(1L, List.of("1", "2"));

        assertEquals(2, claves.size());
        Set<String> distintas = new HashSet<>();
        for (CandidatoClaveDTO c : claves) {
            assertTrue(c.getClaveIngreso().matches("^(?=.*[A-Z])(?=.*[0-9])[A-Z0-9]{8}$"), c.getClaveIngreso());
            distintas.add(c.getClaveIngreso());
        }
        assertEquals(2, distintas.size());
        verify(evaluacionDAO, never()).save(any());
    }

    @Test
    void todasLasClavesGeneradasTienenLetrasYDigitos() {
        for (int i = 0; i < 500; i++) {
            assertTrue(gestor.generarClave().matches("^(?=.*[A-Z])(?=.*[0-9])[A-Z0-9]{8}$"));
        }
    }

    // ---------- finalizar (12-13) ----------

    @Test
    void finalizarCreaLaEvaluacionConUnCuestionarioActivoPorCandidato() {
        candidatosValidos(candidato("1", "Pérez", "Ana"), candidato("2", "Gómez", "Luis"));
        puestoConCompetencia(liderazgo, 6.0);
        factorConPreguntas(liderazgo, 100L, 2);
        when(evaluacionDAO.save(any(Evaluacion.class))).thenAnswer(i -> {
            Evaluacion e = i.getArgument(0);
            e.setId(55L);
            return e;
        });

        EvaluacionGeneradaDTO resultado = gestor.generarEvaluacion(1L,
                List.of(new ClaveCandidatoDTO("1", "ABCD2345"), new ClaveCandidatoDTO("2", "WXYZ6789")));

        ArgumentCaptor<Evaluacion> captor = ArgumentCaptor.forClass(Evaluacion.class);
        verify(evaluacionDAO).save(captor.capture());
        Evaluacion guardada = captor.getValue();
        assertEquals(puesto, guardada.getPuesto());
        assertNotNull(guardada.getFechaCreacion());
        assertEquals(2, guardada.getCuestionarios().size());
        for (Cuestionario q : guardada.getCuestionarios()) {
            assertEquals(TipoEstado.ACTIVO, q.getEstado());
            assertEquals(0, q.getCantidadAccesos());
            assertEquals(guardada, q.getEvaluacion());
        }
        assertEquals("ABCD2345", guardada.getCuestionarios().get(0).getClaveIngreso());
        assertEquals(55L, resultado.idEvaluacion());
        assertEquals(2, resultado.candidatos().size());
    }

    @Test
    void finalizarRechazaClavesInvalidasORepetidas() {
        assertThrows(IllegalArgumentException.class, () -> gestor.generarEvaluacion(1L, List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> gestor.generarEvaluacion(1L, List.of(new ClaveCandidatoDTO("1", "ABC"))));
        assertThrows(IllegalArgumentException.class,
                () -> gestor.generarEvaluacion(1L, List.of(new ClaveCandidatoDTO("1", "ABCDEFGH"))));   // sin dígitos
        assertThrows(IllegalArgumentException.class,
                () -> gestor.generarEvaluacion(1L, List.of(new ClaveCandidatoDTO("1", "ABCD2345"), new ClaveCandidatoDTO("2", "ABCD2345"))));
        assertThrows(IllegalArgumentException.class,
                () -> gestor.generarEvaluacion(1L, List.of(new ClaveCandidatoDTO("1", "ABCD2345"), new ClaveCandidatoDTO("1", "WXYZ6789"))));
        verify(evaluacionDAO, never()).save(any());
    }

    @Test
    void finalizarVuelveAValidarQueNoHayCuestionariosVigentes() {
        when(candidatosDAO.findAllById(List.of("1"))).thenReturn(List.of(candidato("1", "Pérez", "Ana")));
        Cuestionario enProceso = new Cuestionario();
        enProceso.setCandidato(candidato("1", "Pérez", "Ana"));
        when(cuestionarioDAO.findByCandidatoNroCandidatoInAndEstadoIn(any(), any())).thenReturn(List.of(enProceso));

        assertThrows(IllegalStateException.class,
                () -> gestor.generarEvaluacion(1L, List.of(new ClaveCandidatoDTO("1", "ABCD2345"))));
        verify(evaluacionDAO, never()).save(any());
    }

    // ---------- exportación (14-17) ----------

    @Test
    void exportaUnExcelConLosCandidatosYSusClavesConElNombreDelCaso() throws Exception {
        Evaluacion ev = new Evaluacion();
        ev.setId(9L);
        ev.setPuesto(puesto);
        ev.getCuestionarios().add(cuestionario(candidato("2", "Zárate", "Luis"), "WXYZ6789"));
        ev.getCuestionarios().add(cuestionario(candidato("1", "Álvarez", "Ana"), "ABCD2345"));
        when(evaluacionDAO.findById(9L)).thenReturn(Optional.of(ev));

        ArchivoExcelDTO archivo = gestor.exportarExcel(9L, LocalDateTime.of(2026, 12, 11, 9, 5));

        assertEquals("2026-12-11-09-05-Analista_Sr_de_Gestion.xls", archivo.nombre());
        assertEquals("2026-12-11-09-05-Analista_Sr_de_Gestion.xls", ev.getNombreArchivoExcel());
        verify(evaluacionDAO).save(ev);
        try (HSSFWorkbook libro = new HSSFWorkbook(new ByteArrayInputStream(archivo.contenido()))) {
            Sheet hoja = libro.getSheetAt(0);
            assertEquals("Clave de Ingreso", hoja.getRow(0).getCell(4).getStringCellValue());
            assertEquals("Álvarez", hoja.getRow(1).getCell(0).getStringCellValue());
            assertEquals("ABCD2345", hoja.getRow(1).getCell(4).getStringCellValue());
            assertEquals("Zárate", hoja.getRow(2).getCell(0).getStringCellValue());
            assertEquals(3, hoja.getPhysicalNumberOfRows());
        }
    }

    @Test
    void exportarEvaluacionInexistenteFalla() {
        when(evaluacionDAO.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> gestor.exportarExcel(1L));
    }

    @Test
    void nombreDeArchivoSinAcentosNiCaracteresInvalidos() {
        assertEquals("Analista_Sr_de_Gestion", GestorEvaluacion.nombreParaArchivo("  Analista Sr. de Gestión "));
        assertEquals("Funcion", GestorEvaluacion.nombreParaArchivo("///"));
        assertEquals("Funcion", GestorEvaluacion.nombreParaArchivo(null));
    }

    // ---------- auxiliares ----------

    private static Candidato candidato(String nro, String apellido, String nombre) {
        Candidato c = new Candidato();
        c.setNroCandidato(nro);
        c.setApellido(apellido);
        c.setNombre(nombre);
        c.setTipoDocumento("DNI");
        c.setNroDocumento("3000" + nro);
        c.setEliminado(false);
        return c;
    }

    private static Cuestionario cuestionario(Candidato c, String clave) {
        Cuestionario q = new Cuestionario();
        q.setCandidato(c);
        q.setClaveIngreso(clave);
        return q;
    }

    private void candidatosValidos(Candidato... candidatos) {
        List<String> nros = java.util.Arrays.stream(candidatos).map(Candidato::getNroCandidato).toList();
        when(candidatosDAO.findAllById(nros)).thenReturn(List.of(candidatos));
        when(cuestionarioDAO.findByCandidatoNroCandidatoInAndEstadoIn(any(), any())).thenReturn(List.of());
    }

    private void puestoConCompetencia(Competencia c, double ponderacion) {
        PuestoCompetencia pc = new PuestoCompetencia();
        pc.setPuesto(puesto);
        pc.setCompetencia(c);
        pc.setPonderacionRequerida(ponderacion);
        when(puestoDAO.findById(1L)).thenReturn(Optional.of(puesto));
        when(puestoCompetenciaDAO.findByPuestoId(1L)).thenReturn(List.of(pc));
    }

    private static Factor factor(Long id) {
        Factor f = new Factor();
        f.setId(id);
        return f;
    }

    private void factorConPreguntas(Competencia c, Long idFactor, int cantidad) {
        when(factorDAO.findByCompetenciaIdAndEliminadoFalseOrderByNroOrdenAsc(c.getId())).thenReturn(List.of(factor(idFactor)));
        when(preguntasDAO.findByFactorIdAndEliminadoFalse(idFactor)).thenReturn(java.util.Collections.nCopies(cantidad, new Pregunta()));
    }
}

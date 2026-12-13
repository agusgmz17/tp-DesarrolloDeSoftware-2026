package grupo25.impltp.gestores;

import grupo25.impltp.dao.FactorDAO;
import grupo25.impltp.dao.OpcionDeRespuestaDAO;
import grupo25.impltp.dao.PreguntasDAO;
import grupo25.impltp.dao.RespuestaCuestionarioDAO;
import grupo25.impltp.dto.ItemRespuestaDTO;
import grupo25.impltp.dto.PreguntaDTO;
import grupo25.impltp.entidades.Competencia;
import grupo25.impltp.entidades.Factor;
import grupo25.impltp.entidades.ItemsRespuesta;
import grupo25.impltp.entidades.OpcionDeRespuesta;
import grupo25.impltp.entidades.Pregunta;
import grupo25.impltp.excepciones.ValidacionException;
import grupo25.impltp.gestores.observer.AuditoriaPreguntaObserver;
import grupo25.impltp.gestores.observer.EventoPregunta;
import grupo25.impltp.gestores.observer.ObservadorPregunta;
import grupo25.impltp.gestores.observer.TipoEventoPregunta;
import grupo25.impltp.web.RecursoNoEncontradoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
    private FactorDAO factorDAO;
    @Mock
    private OpcionDeRespuestaDAO opcionDeRespuestaDAO;
    @Mock
    private RespuestaCuestionarioDAO respuestaCuestionarioDAO;
    @Mock
    private GestorAuditoria gestorAuditoria;

    private GestorPreguntas gestor;

    @BeforeEach
    void setUp() {
        gestor = new GestorPreguntas(
                preguntasDAO,
                factorDAO,
                opcionDeRespuestaDAO,
                respuestaCuestionarioDAO,
                List.of(new AuditoriaPreguntaObserver(gestorAuditoria))
        );
    }

    private Factor factorActivo(Long id) {
        Competencia competencia = new Competencia();
        competencia.setId(1L);
        competencia.setNombre("LIDERAZGO");
        Factor factor = new Factor();
        factor.setId(id);
        factor.setNombre("GESTIÓN DEL TIEMPO");
        factor.setCompetencia(competencia);
        factor.setEliminado(false);
        return factor;
    }

    private OpcionDeRespuesta opcionActiva(int id, String nombre) {
        OpcionDeRespuesta op = new OpcionDeRespuesta();
        op.setId(id);
        op.setNombre(nombre);
        op.setDescripcion(nombre);
        op.setEliminado(false);
        return op;
    }

    private ItemsRespuesta itemEntidad(int id, int orden, double ponderacion, OpcionDeRespuesta opcion) {
        ItemsRespuesta item = new ItemsRespuesta();
        item.setId(id);
        item.setOrden(orden);
        item.setPonderacion(ponderacion);
        item.setOpcionDeRespuesta(opcion);
        return item;
    }

    private Pregunta pregunta(int id, String nombre, boolean eliminada) {
        Pregunta p = new Pregunta();
        p.setId(id);
        p.setNombre(nombre);
        p.setEnunciado("¿Cómo organiza su agenda?");
        p.setDescripcion("desc");
        p.setFactor(factorActivo(5L));
        p.setEliminado(eliminada);
        return p;
    }

    private ItemRespuestaDTO itemDto(int orden, long idOpcion, Double ponderacion) {
        ItemRespuestaDTO item = new ItemRespuestaDTO();
        item.setOrden(orden);
        item.setIdOpcionRespuesta(idOpcion);
        item.setPonderacion(ponderacion);
        return item;
    }

    private PreguntaDTO dtoValido() {
        PreguntaDTO dto = new PreguntaDTO();
        dto.setIdFactor(5L);
        dto.setNombre("  priorización diaria  ");
        dto.setEnunciado("  ¿cómo prioriza sus tareas?  ");
        dto.setDescripcion("  opcional  ");
        dto.setRespuestas(List.of(
                itemDto(1, 10L, 6.0),
                itemDto(2, 11L, 4.0)
        ));
        return dto;
    }

    // ---------- CU020: buscar ----------

    @Test
    void buscarRecortaEspaciosYMapeaALosDTO() {
        when(preguntasDAO.buscarPorCriterio("lider", "", "")).thenReturn(List.of(pregunta(3, "P1", false)));

        List<PreguntaDTO> resultado = gestor.buscarPreguntas("  lider ", null, null);

        assertEquals(1, resultado.size());
        PreguntaDTO dto = resultado.get(0);
        assertEquals(3L, dto.getId());
        assertEquals("P1", dto.getNombre());
        assertEquals("GESTIÓN DEL TIEMPO", dto.getNombreFactor());
        assertEquals(5L, dto.getIdFactor());
        assertEquals("LIDERAZGO", dto.getNombreCompetencia());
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

    // ---------- CU021: dar de alta ----------

    @Test
    void darAltaNormalizaAMayusculasGuardaYRegistraAuditoria() {
        when(factorDAO.findById(5L)).thenReturn(Optional.of(factorActivo(5L)));
        when(preguntasDAO.existsByFactorIdAndNombreIgnoreCaseAndEliminadoFalse(5L, "PRIORIZACIÓN DIARIA"))
                .thenReturn(false);
        when(preguntasDAO.existsByFactorIdAndEnunciadoIgnoreCaseAndEliminadoFalse(5L, "¿CÓMO PRIORIZA SUS TAREAS?"))
                .thenReturn(false);
        when(opcionDeRespuestaDAO.findById(10)).thenReturn(Optional.of(opcionActiva(10, "SIEMPRE")));
        when(opcionDeRespuestaDAO.findById(11)).thenReturn(Optional.of(opcionActiva(11, "A VECES")));
        when(preguntasDAO.save(any(Pregunta.class))).thenAnswer(inv -> {
            Pregunta p = inv.getArgument(0);
            p.setId(42);
            return p;
        });

        PreguntaDTO creada = gestor.darAltaPregunta(dtoValido(), "CONSULTOR");

        assertEquals(42L, creada.getId());
        assertEquals("PRIORIZACIÓN DIARIA", creada.getNombre());
        assertEquals("¿CÓMO PRIORIZA SUS TAREAS?", creada.getEnunciado());
        assertEquals("OPCIONAL", creada.getDescripcion());
        assertEquals(2, creada.getRespuestas().size());
        verify(gestorAuditoria).registrarOperacion("CONSULTOR", "ALTA Pregunta", "Pregunta: PRIORIZACIÓN DIARIA (ID: 42)");
    }

    @Test
    void darAltaSinCamposObligatoriosInformaTodasLasOmisiones() {
        PreguntaDTO vacio = new PreguntaDTO();

        ValidacionException ex = assertThrows(ValidacionException.class,
                () -> gestor.darAltaPregunta(vacio, "CONSULTOR"));

        assertEquals(4, ex.getDetalles().size());
        verifyNoInteractions(preguntasDAO, factorDAO, opcionDeRespuestaDAO, gestorAuditoria);
    }

    @Test
    void darAltaConCamposExcedidosInformaTodosLosExcesos() {
        PreguntaDTO dto = dtoValido();
        dto.setNombre("A".repeat(GestorPreguntas.MAX_NOMBRE + 1));
        dto.setEnunciado("B".repeat(GestorPreguntas.MAX_ENUNCIADO + 1));
        dto.setDescripcion("C".repeat(GestorPreguntas.MAX_DESCRIPCION + 1));

        ValidacionException ex = assertThrows(ValidacionException.class,
                () -> gestor.darAltaPregunta(dto, "CONSULTOR"));

        assertEquals(3, ex.getDetalles().size());
        verifyNoInteractions(preguntasDAO, factorDAO, gestorAuditoria);
    }

    @Test
    void darAltaConPonderacionesQueNoSumanDiezFalla() {
        PreguntaDTO dto = dtoValido();
        dto.setRespuestas(List.of(itemDto(1, 10L, 5.0), itemDto(2, 11L, 3.0)));

        ValidacionException ex = assertThrows(ValidacionException.class,
                () -> gestor.darAltaPregunta(dto, "CONSULTOR"));

        assertTrue(ex.getDetalles().get(0).contains("10"));
        verifyNoInteractions(preguntasDAO, gestorAuditoria);
    }

    @Test
    void darAltaConPonderacionNegativaFalla() {
        PreguntaDTO dto = dtoValido();
        dto.setRespuestas(List.of(itemDto(1, 10L, 12.0), itemDto(2, 11L, -2.0)));

        assertThrows(ValidacionException.class, () -> gestor.darAltaPregunta(dto, "CONSULTOR"));
        verifyNoInteractions(preguntasDAO, gestorAuditoria);
    }

    @Test
    void darAltaConFactorInexistenteDa404() {
        when(factorDAO.findById(5L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> gestor.darAltaPregunta(dtoValido(), "CONSULTOR"));
        verifyNoInteractions(preguntasDAO, gestorAuditoria);
    }

    @Test
    void darAltaConNombreDuplicadoEnElMismoFactorDaConflicto() {
        when(factorDAO.findById(5L)).thenReturn(Optional.of(factorActivo(5L)));
        when(preguntasDAO.existsByFactorIdAndNombreIgnoreCaseAndEliminadoFalse(5L, "PRIORIZACIÓN DIARIA"))
                .thenReturn(true);
        when(preguntasDAO.existsByFactorIdAndEnunciadoIgnoreCaseAndEliminadoFalse(5L, "¿CÓMO PRIORIZA SUS TAREAS?"))
                .thenReturn(false);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> gestor.darAltaPregunta(dtoValido(), "CONSULTOR"));

        assertTrue(ex.getMessage().contains("nombre"));
        verify(preguntasDAO, never()).save(any());
    }

    @Test
    void darAltaConEnunciadoDuplicadoEnElMismoFactorDaConflicto() {
        when(factorDAO.findById(5L)).thenReturn(Optional.of(factorActivo(5L)));
        when(preguntasDAO.existsByFactorIdAndNombreIgnoreCaseAndEliminadoFalse(5L, "PRIORIZACIÓN DIARIA"))
                .thenReturn(false);
        when(preguntasDAO.existsByFactorIdAndEnunciadoIgnoreCaseAndEliminadoFalse(5L, "¿CÓMO PRIORIZA SUS TAREAS?"))
                .thenReturn(true);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> gestor.darAltaPregunta(dtoValido(), "CONSULTOR"));

        assertTrue(ex.getMessage().contains("enunciado"));
        verify(preguntasDAO, never()).save(any());
    }

    // ---------- CU022: obtener por id y modificar ----------

    @Test
    void obtenerPorIdDevuelvePreguntaActivaConRespuestasOrdenadas() {
        Pregunta p = pregunta(7, "P7", false);
        p.agregarItemRespuesta(itemEntidad(102, 2, 3.0, opcionActiva(11, "A VECES")));
        p.agregarItemRespuesta(itemEntidad(101, 1, 7.0, opcionActiva(10, "SIEMPRE")));
        when(preguntasDAO.findById(7)).thenReturn(Optional.of(p));

        PreguntaDTO dto = gestor.obtenerPreguntaPorId(7L);

        assertEquals(7L, dto.getId());
        assertEquals("P7", dto.getNombre());
        assertEquals("LIDERAZGO", dto.getNombreCompetencia());
        assertEquals("GESTIÓN DEL TIEMPO", dto.getNombreFactor());
        assertEquals(2, dto.getRespuestas().size());
        assertEquals(1, dto.getRespuestas().get(0).getOrden());
        assertEquals("SIEMPRE", dto.getRespuestas().get(0).getDescripcion());
        assertEquals(2, dto.getRespuestas().get(1).getOrden());
        assertEquals("A VECES", dto.getRespuestas().get(1).getDescripcion());
    }

    @Test
    void obtenerPorIdInexistenteOEliminadaDa404() {
        when(preguntasDAO.findById(99)).thenReturn(Optional.empty());
        when(preguntasDAO.findById(8)).thenReturn(Optional.of(pregunta(8, "P8", true)));

        assertThrows(RecursoNoEncontradoException.class, () -> gestor.obtenerPreguntaPorId(99L));
        assertThrows(RecursoNoEncontradoException.class, () -> gestor.obtenerPreguntaPorId(8L));
        assertThrows(RecursoNoEncontradoException.class, () -> gestor.obtenerPreguntaPorId(null));
    }

    @Test
    void modificarNormalizaActualizaOpcionesMantieneFactorYRegistraAuditoria() {
        OpcionDeRespuesta op10 = opcionActiva(10, "SIEMPRE");
        OpcionDeRespuesta op11 = opcionActiva(11, "A VECES");
        OpcionDeRespuesta op12 = opcionActiva(12, "NUNCA");

        Pregunta p = pregunta(7, "P7", false);
        p.agregarItemRespuesta(itemEntidad(100, 1, 7.0, op10));
        p.agregarItemRespuesta(itemEntidad(101, 2, 3.0, op11));

        PreguntaDTO entrada = new PreguntaDTO();
        entrada.setIdFactor(999L); // Factor es solo lectura en CU022: no debe sobrescribirse
        entrada.setNombre("  priorización actualizada  ");
        entrada.setEnunciado("  ¿cómo organiza hoy sus tareas?  ");
        entrada.setDescripcion("  nueva desc  ");
        entrada.setRespuestas(List.of(
                itemDto(1, 10L, 4.0),
                itemDto(2, 12L, 6.0)
        ));

        when(preguntasDAO.findById(7)).thenReturn(Optional.of(p));
        when(preguntasDAO.existsByFactorIdAndNombreIgnoreCaseAndEliminadoFalseAndIdNot(5L, "PRIORIZACIÓN ACTUALIZADA", 7))
                .thenReturn(false);
        when(preguntasDAO.existsByFactorIdAndEnunciadoIgnoreCaseAndEliminadoFalseAndIdNot(5L, "¿CÓMO ORGANIZA HOY SUS TAREAS?", 7))
                .thenReturn(false);
        when(opcionDeRespuestaDAO.findById(10)).thenReturn(Optional.of(op10));
        when(opcionDeRespuestaDAO.findById(12)).thenReturn(Optional.of(op12));
        when(preguntasDAO.save(p)).thenReturn(p);

        PreguntaDTO actualizada = gestor.modificarPregunta(7L, entrada, "CONSULTOR");

        assertEquals(7L, actualizada.getId());
        assertEquals(5L, actualizada.getIdFactor());
        assertEquals("PRIORIZACIÓN ACTUALIZADA", actualizada.getNombre());
        assertEquals("¿CÓMO ORGANIZA HOY SUS TAREAS?", actualizada.getEnunciado());
        assertEquals("NUEVA DESC", actualizada.getDescripcion());
        assertEquals(2, actualizada.getRespuestas().size());
        assertEquals(100L, actualizada.getRespuestas().get(0).getId());
        assertEquals(4.0, actualizada.getRespuestas().get(0).getPonderacion());
        assertEquals(12L, actualizada.getRespuestas().get(1).getIdOpcionRespuesta());
        assertEquals(6.0, actualizada.getRespuestas().get(1).getPonderacion());
        verify(preguntasDAO).save(p);
        verify(gestorAuditoria).registrarOperacion(
                "CONSULTOR",
                "MODIFICACION Pregunta",
                "Pregunta: PRIORIZACIÓN ACTUALIZADA (ID: 7)"
        );
    }

    @Test
    void modificarPreguntaInexistenteOEliminadaDa404() {
        when(preguntasDAO.findById(99)).thenReturn(Optional.empty());
        when(preguntasDAO.findById(8)).thenReturn(Optional.of(pregunta(8, "P8", true)));

        assertThrows(RecursoNoEncontradoException.class,
                () -> gestor.modificarPregunta(99L, dtoValido(), "CONSULTOR"));
        assertThrows(RecursoNoEncontradoException.class,
                () -> gestor.modificarPregunta(8L, dtoValido(), "CONSULTOR"));
        verify(preguntasDAO, never()).save(any());
        verifyNoInteractions(gestorAuditoria);
    }

    @Test
    void modificarSinCamposObligatoriosInformaTodasLasOmisiones() {
        when(preguntasDAO.findById(7)).thenReturn(Optional.of(pregunta(7, "P7", false)));

        ValidacionException ex = assertThrows(ValidacionException.class,
                () -> gestor.modificarPregunta(7L, new PreguntaDTO(), "CONSULTOR"));

        assertEquals(3, ex.getDetalles().size());
        verify(preguntasDAO, never()).save(any());
        verifyNoInteractions(gestorAuditoria);
    }

    @Test
    void modificarConCamposExcedidosInformaTodosLosExcesos() {
        when(preguntasDAO.findById(7)).thenReturn(Optional.of(pregunta(7, "P7", false)));
        PreguntaDTO dto = dtoValido();
        dto.setNombre("A".repeat(GestorPreguntas.MAX_NOMBRE + 1));
        dto.setEnunciado("B".repeat(GestorPreguntas.MAX_ENUNCIADO + 1));
        dto.setDescripcion("C".repeat(GestorPreguntas.MAX_DESCRIPCION + 1));

        ValidacionException ex = assertThrows(ValidacionException.class,
                () -> gestor.modificarPregunta(7L, dto, "CONSULTOR"));

        assertEquals(3, ex.getDetalles().size());
        verify(preguntasDAO, never()).save(any());
        verifyNoInteractions(gestorAuditoria);
    }

    @Test
    void modificarConPonderacionesQueNoSumanDiezFalla() {
        when(preguntasDAO.findById(7)).thenReturn(Optional.of(pregunta(7, "P7", false)));
        PreguntaDTO dto = dtoValido();
        dto.setRespuestas(List.of(itemDto(1, 10L, 5.0), itemDto(2, 11L, 3.0)));

        ValidacionException ex = assertThrows(ValidacionException.class,
                () -> gestor.modificarPregunta(7L, dto, "CONSULTOR"));

        assertTrue(ex.getDetalles().get(0).contains("10"));
        verify(preguntasDAO, never()).save(any());
        verifyNoInteractions(gestorAuditoria);
    }

    @Test
    void modificarConPonderacionNegativaFalla() {
        when(preguntasDAO.findById(7)).thenReturn(Optional.of(pregunta(7, "P7", false)));
        PreguntaDTO dto = dtoValido();
        dto.setRespuestas(List.of(itemDto(1, 10L, 12.0), itemDto(2, 11L, -2.0)));

        assertThrows(ValidacionException.class,
                () -> gestor.modificarPregunta(7L, dto, "CONSULTOR"));
        verify(preguntasDAO, never()).save(any());
        verifyNoInteractions(gestorAuditoria);
    }

    @Test
    void modificarConOpcionRepetidaFalla() {
        when(preguntasDAO.findById(7)).thenReturn(Optional.of(pregunta(7, "P7", false)));
        PreguntaDTO dto = dtoValido();
        dto.setRespuestas(List.of(itemDto(1, 10L, 5.0), itemDto(2, 10L, 5.0)));

        assertThrows(ValidacionException.class,
                () -> gestor.modificarPregunta(7L, dto, "CONSULTOR"));
        verify(preguntasDAO, never()).save(any());
        verifyNoInteractions(gestorAuditoria);
    }

    @Test
    void modificarConNombreDuplicadoEnOtraPreguntaDaConflicto() {
        when(preguntasDAO.findById(7)).thenReturn(Optional.of(pregunta(7, "P7", false)));
        when(preguntasDAO.existsByFactorIdAndNombreIgnoreCaseAndEliminadoFalseAndIdNot(5L, "PRIORIZACIÓN DIARIA", 7))
                .thenReturn(true);
        when(preguntasDAO.existsByFactorIdAndEnunciadoIgnoreCaseAndEliminadoFalseAndIdNot(5L, "¿CÓMO PRIORIZA SUS TAREAS?", 7))
                .thenReturn(false);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> gestor.modificarPregunta(7L, dtoValido(), "CONSULTOR"));

        assertTrue(ex.getMessage().contains("nombre"));
        verify(preguntasDAO, never()).save(any());
        verifyNoInteractions(gestorAuditoria);
    }

    @Test
    void modificarConEnunciadoDuplicadoEnOtraPreguntaDaConflicto() {
        when(preguntasDAO.findById(7)).thenReturn(Optional.of(pregunta(7, "P7", false)));
        when(preguntasDAO.existsByFactorIdAndNombreIgnoreCaseAndEliminadoFalseAndIdNot(5L, "PRIORIZACIÓN DIARIA", 7))
                .thenReturn(false);
        when(preguntasDAO.existsByFactorIdAndEnunciadoIgnoreCaseAndEliminadoFalseAndIdNot(5L, "¿CÓMO PRIORIZA SUS TAREAS?", 7))
                .thenReturn(true);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> gestor.modificarPregunta(7L, dtoValido(), "CONSULTOR"));

        assertTrue(ex.getMessage().contains("enunciado"));
        verify(preguntasDAO, never()).save(any());
        verifyNoInteractions(gestorAuditoria);
    }

    @Test
    void modificarConOpcionInexistenteDa404() {
        when(preguntasDAO.findById(7)).thenReturn(Optional.of(pregunta(7, "P7", false)));
        when(preguntasDAO.existsByFactorIdAndNombreIgnoreCaseAndEliminadoFalseAndIdNot(5L, "PRIORIZACIÓN DIARIA", 7))
                .thenReturn(false);
        when(preguntasDAO.existsByFactorIdAndEnunciadoIgnoreCaseAndEliminadoFalseAndIdNot(5L, "¿CÓMO PRIORIZA SUS TAREAS?", 7))
                .thenReturn(false);
        when(opcionDeRespuestaDAO.findById(10)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> gestor.modificarPregunta(7L, dtoValido(), "CONSULTOR"));
        verify(preguntasDAO, never()).save(any());
        verifyNoInteractions(gestorAuditoria);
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

    // ---------- Patrón Observer ----------

    @Test
    void notificaATodosLosObservadoresSuscriptosYDejaDeNotificarAlDesuscribir() {
        List<EventoPregunta> eventosRecibidos = new ArrayList<>();
        ObservadorPregunta observadorExtra = (observable, evento) -> eventosRecibidos.add(evento);
        gestor.addObserver(observadorExtra);

        Pregunta p = pregunta(7, "P7", false);
        when(preguntasDAO.findById(7)).thenReturn(Optional.of(p));
        when(preguntasDAO.existsByFactorIdAndNombreIgnoreCaseAndEliminadoFalseAndIdNot(5L, "PRIORIZACIÓN DIARIA", 7))
                .thenReturn(false);
        when(preguntasDAO.existsByFactorIdAndEnunciadoIgnoreCaseAndEliminadoFalseAndIdNot(5L, "¿CÓMO PRIORIZA SUS TAREAS?", 7))
                .thenReturn(false);
        when(opcionDeRespuestaDAO.findById(10)).thenReturn(Optional.of(opcionActiva(10, "SIEMPRE")));
        when(opcionDeRespuestaDAO.findById(11)).thenReturn(Optional.of(opcionActiva(11, "A VECES")));
        when(preguntasDAO.save(p)).thenReturn(p);

        gestor.modificarPregunta(7L, dtoValido(), "CONSULTOR");

        assertEquals(1, eventosRecibidos.size());
        assertEquals(TipoEventoPregunta.MODIFICACION, eventosRecibidos.get(0).tipo());
        assertEquals(7, eventosRecibidos.get(0).idPregunta());
        assertEquals("PRIORIZACIÓN DIARIA", eventosRecibidos.get(0).nombrePregunta());

        // Al desuscribirlo, no recibe la siguiente notificación
        assertTrue(gestor.removeObserver(observadorExtra));
        gestor.darBajaPregunta(7L, "CONSULTOR");

        assertEquals(1, eventosRecibidos.size());
        verify(gestorAuditoria).registrarOperacion("CONSULTOR", "BAJA Pregunta", "Pregunta: PRIORIZACIÓN DIARIA (ID: 7)");
    }

    @Test
    void modificarNoPermiteQuitarUnaOpcionYaElegidaEnUnCuestionario() {
        OpcionDeRespuesta op10 = opcionActiva(10, "SIEMPRE");
        OpcionDeRespuesta op11 = opcionActiva(11, "A VECES");
        OpcionDeRespuesta op12 = opcionActiva(12, "NUNCA");

        Pregunta p = pregunta(7, "P7", false);
        p.agregarItemRespuesta(itemEntidad(100, 1, 7.0, op10));
        p.agregarItemRespuesta(itemEntidad(101, 2, 3.0, op11));

        PreguntaDTO entrada = new PreguntaDTO();
        entrada.setNombre("Priorización");
        entrada.setEnunciado("¿Cómo prioriza?");
        entrada.setRespuestas(List.of(itemDto(1, 10L, 4.0), itemDto(2, 12L, 6.0)));

        when(preguntasDAO.findById(7)).thenReturn(Optional.of(p));
        when(opcionDeRespuestaDAO.findById(10)).thenReturn(Optional.of(op10));
        when(opcionDeRespuestaDAO.findById(12)).thenReturn(Optional.of(op12));
        when(respuestaCuestionarioDAO.existsByItemSeleccionadoId(101)).thenReturn(true);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> gestor.modificarPregunta(7L, entrada, "CONSULTOR"));

        assertTrue(ex.getMessage().contains("A VECES"));
        assertEquals(2, p.getItemsRespuesta().size());
        verify(preguntasDAO, never()).save(any());
        verifyNoInteractions(gestorAuditoria);
    }

    @Test
    void elIdDelItemNoSeUsaComoReemplazoDelIdDeLaOpcion() {
        PreguntaDTO dto = dtoValido();
        ItemRespuestaDTO sinOpcion = new ItemRespuestaDTO();
        sinOpcion.setId(10L);
        sinOpcion.setOrden(1);
        sinOpcion.setPonderacion(6.0);
        dto.setRespuestas(List.of(sinOpcion, itemDto(2, 11L, 4.0)));

        ValidacionException ex = assertThrows(ValidacionException.class,
                () -> gestor.darAltaPregunta(dto, "CONSULTOR"));

        assertTrue(ex.getDetalles().contains("Todas las filas de opciones de respuesta deben tener una opción válida."));
        verify(preguntasDAO, never()).save(any());
    }
}

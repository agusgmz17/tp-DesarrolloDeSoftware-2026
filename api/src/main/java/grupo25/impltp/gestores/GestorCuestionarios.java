package grupo25.impltp.gestores;

import grupo25.impltp.dao.*;
import grupo25.impltp.dto.CuestionarioDTO;
import grupo25.impltp.dto.ItemRespuestaDTO;
import grupo25.impltp.dto.PreguntaDTO;
import grupo25.impltp.entidades.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class GestorCuestionarios {

    // Parámetros de configuración del sistema
    private static final int MAX_ACCESOS = 5;
    private static final int DIAS_MAX_ACTIVO = 15;
    private static final int HORAS_MAX_EN_PROCESO = 24;
    private static final int PREGUNTAS_POR_FACTOR = 2;
    private static final int PREGUNTAS_POR_BLOQUE = 2;

    private final CuestionarioDAO cuestionarioDAO;
    private final PuestoCompetenciaDAO puestoCompetenciaDAO;
    private final FactorDAO factorDAO;
    private final PreguntasDAO preguntasDAO;
    private final ItemsRespuestaDAO itemsRespuestaDAO;
    private final RespuestaCuestionarioDAO respuestaCuestionarioDAO;
    private final ResultadoCompetenciaDAO resultadoCompetenciaDAO;
    private final EvaluacionDAO evaluacionDAO;

    public GestorCuestionarios(CuestionarioDAO cuestionarioDAO,
                               PuestoCompetenciaDAO puestoCompetenciaDAO,
                               FactorDAO factorDAO,
                               PreguntasDAO preguntasDAO,
                               ItemsRespuestaDAO itemsRespuestaDAO,
                               RespuestaCuestionarioDAO respuestaCuestionarioDAO,
                               ResultadoCompetenciaDAO resultadoCompetenciaDAO,
                               EvaluacionDAO evaluacionDAO) {
        this.cuestionarioDAO = cuestionarioDAO;
        this.puestoCompetenciaDAO = puestoCompetenciaDAO;
        this.factorDAO = factorDAO;
        this.preguntasDAO = preguntasDAO;
        this.itemsRespuestaDAO = itemsRespuestaDAO;
        this.respuestaCuestionarioDAO = respuestaCuestionarioDAO;
        this.resultadoCompetenciaDAO = resultadoCompetenciaDAO;
        this.evaluacionDAO = evaluacionDAO;
    }

    /**
     * CU001 FA 3.A + Precondiciones y FA 1.A / 1.B de CU026:
     * Valida credenciales del candidato, vencimientos y cantidad máxima de accesos.
     */
    @Transactional(noRollbackFor = IllegalStateException.class)
    public Cuestionario validarIngresoCandidato(String tipoDocumento, String nroDocumento, String clave) {
        List<TipoEstado> estadosValidos = List.of(TipoEstado.ACTIVO, TipoEstado.EN_PROCESO);

        Cuestionario c = cuestionarioDAO
                .findFirstByCandidatoTipoDocumentoAndCandidatoNroDocumentoAndClaveIngresoAndEstadoIn(
                        tipoDocumento, nroDocumento, clave, estadosValidos)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Los datos ingresados no son válidos o no existe un cuestionario para el Candidato."));

        Date ahora = new Date();

        // Precondición: cantidad máxima de accesos
        int accesos = (c.getCantidadAccesos() == null) ? 0 : c.getCantidadAccesos();
        if (accesos >= MAX_ACCESOS) {
            c.setEstado(TipoEstado.INCOMPLETO);
            c.setFechaCambioEstado(ahora);
            cuestionarioDAO.save(c);
            throw new IllegalStateException(
                    "Se superó la cantidad máxima de accesos permitidos (" + MAX_ACCESOS + "). El cuestionario pasó a estado INCOMPLETO.");
        }

        // FA 1.B: superó el tiempo máximo en estado ACTIVO
        if (c.getEstado() == TipoEstado.ACTIVO && c.getFechaCreacion() != null) {
            long dias = TimeUnit.MILLISECONDS.toDays(ahora.getTime() - c.getFechaCreacion().getTime());
            if (dias > DIAS_MAX_ACTIVO) {
                c.setEstado(TipoEstado.SIN_CONTESTAR);
                c.setFechaCambioEstado(ahora);
                cuestionarioDAO.save(c);
                throw new IllegalStateException(
                        "Se superó el tiempo máximo permitido para iniciar el cuestionario. Pasó a estado SIN CONTESTAR.");
            }
        }

        // FA 1.A: superó el tiempo máximo para completar (EN_PROCESO)
        if (c.getEstado() == TipoEstado.EN_PROCESO && c.getFechaInicio() != null) {
            long horas = TimeUnit.MILLISECONDS.toHours(ahora.getTime() - c.getFechaInicio().getTime());
            if (horas > HORAS_MAX_EN_PROCESO) {
                c.setEstado(TipoEstado.INCOMPLETO);
                c.setFechaCambioEstado(ahora);
                cuestionarioDAO.save(c);
                throw new IllegalStateException(
                        "Se superó el tiempo máximo para completar el cuestionario. Pasó a estado INCOMPLETO.");
            }
        }

        // Incrementar accesos
        c.setCantidadAccesos(accesos + 1);
        return cuestionarioDAO.save(c);
    }

    /**
     * Recupera un cuestionario que todavía puede completarse (ACTIVO o EN_PROCESO).
     *
     * @throws IllegalArgumentException si no existe
     * @throws IllegalStateException    si ya está completo, incompleto o sin contestar
     */
    private Cuestionario cuestionarioDisponible(Long idCuestionario) {
        Cuestionario c = cuestionarioDAO.findById(idCuestionario)
                .orElseThrow(() -> new IllegalArgumentException("Cuestionario no encontrado."));
        if (c.getEstado() != TipoEstado.ACTIVO && c.getEstado() != TipoEstado.EN_PROCESO) {
            throw new IllegalStateException("El cuestionario ya no se encuentra disponible para ser completado.");
        }
        return c;
    }

    /**
     * Paso 1 del Diagrama de Secuencia: obtiene los datos básicos para mostrar instrucciones.
     */
    @Transactional(readOnly = true)
    public CuestionarioDTO obtenerCuestionarioActivo(Long idCuestionario) {
        Cuestionario c = cuestionarioDisponible(idCuestionario);

        CuestionarioDTO dto = new CuestionarioDTO();
        dto.setIdCuestionario(c.getId());
        dto.setNombrePuesto(c.getEvaluacion().getPuesto().getNombrePuesto());
        dto.setEstado(c.getEstado().name());
        return dto;
    }

    /**
     * Pasos 2 y 3 del Diagrama de Secuencia:
     * Sortea las preguntas por factor, arma los bloques en BD y pasa el cuestionario a EN_PROCESO.
     */
    @Transactional
    public void iniciarCuestionario(Long idCuestionario) {
        Cuestionario c = cuestionarioDisponible(idCuestionario);

        // Si ya tiene preguntas generadas (reingreso), no las vuelve a sortear
        List<RespuestaCuestionario> existentes =
                respuestaCuestionarioDAO.findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(idCuestionario);

        if (existentes.isEmpty()) {
            // Todos los cuestionarios de una evaluación se basan en el mismo modelo (CU025): el primero
            // que arranca sortea las preguntas y los demás copian esa misma lista y esos bloques.
            // La evaluación se bloquea para que dos candidatos que empiezan a la vez no sorteen modelos distintos.
            Long idEvaluacion = c.getEvaluacion().getId();
            evaluacionDAO.buscarParaActualizar(idEvaluacion);
            // Si el mismo candidato disparó dos pedidos a la vez, el otro pudo generar las preguntas mientras
            // este esperaba el bloqueo: se vuelve a consultar ya dentro de la sección protegida.
            boolean yaGeneradas = !respuestaCuestionarioDAO
                    .findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(idCuestionario).isEmpty();
            if (!yaGeneradas) {
                Optional<Long> conModelo = respuestaCuestionarioDAO.buscarCuestionarioConModelo(idEvaluacion, idCuestionario);
                if (conModelo.isPresent()) {
                    copiarModelo(c, respuestaCuestionarioDAO.findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(conModelo.get()));
                } else {
                    sortearModelo(c);
                }
            }
        }

        Date ahora = new Date();
        if (c.getFechaInicio() == null) {
            c.setFechaInicio(ahora);
        }
        c.setEstado(TipoEstado.EN_PROCESO);
        c.setFechaCambioEstado(ahora);
        cuestionarioDAO.save(c);
    }

    /** Sortea 2 preguntas por factor (solo factores con 2 o más preguntas), las mezcla y arma los bloques. */
    private void sortearModelo(Cuestionario c) {
        Long idPuesto = c.getEvaluacion().getPuesto().getId();
        List<PuestoCompetencia> competenciasPuesto = puestoCompetenciaDAO.findByPuestoId(idPuesto);

        List<Pregunta> preguntasElegidas = new ArrayList<>();

        for (PuestoCompetencia pc : competenciasPuesto) {
            List<Factor> factores = factorDAO.findByCompetenciaIdAndEliminadoFalseOrderByNroOrdenAsc(
                    pc.getCompetencia().getId());

            for (Factor f : factores) {
                List<Pregunta> preguntasFactor = new ArrayList<>(
                        preguntasDAO.findByFactorIdAndEliminadoFalse(f.getId()));

                // Solo factores con al menos 2 preguntas disponibles (regla del CU026)
                if (preguntasFactor.size() >= 2) {
                    Collections.shuffle(preguntasFactor);
                    int cantidad = Math.min(PREGUNTAS_POR_FACTOR, preguntasFactor.size());
                    preguntasElegidas.addAll(preguntasFactor.subList(0, cantidad));
                }
            }
        }

        if (preguntasElegidas.isEmpty()) {
            throw new IllegalStateException("El puesto no posee preguntas suficientes para iniciar el cuestionario.");
        }

        // Mezclar el orden general y repartir en bloques
        Collections.shuffle(preguntasElegidas);
        for (int i = 0; i < preguntasElegidas.size(); i++) {
            int nroBloque = (i / PREGUNTAS_POR_BLOQUE) + 1;
            guardarFila(c, preguntasElegidas.get(i), nroBloque);
        }
    }

    /** Repite las mismas preguntas y bloques del modelo de la evaluación, con todas las respuestas en blanco. */
    private void copiarModelo(Cuestionario c, List<RespuestaCuestionario> modelo) {
        for (RespuestaCuestionario fila : modelo) {
            guardarFila(c, fila.getPregunta(), fila.getNumeroBloque());
        }
    }

    private void guardarFila(Cuestionario c, Pregunta pregunta, int numeroBloque) {
        RespuestaCuestionario rc = new RespuestaCuestionario();
        rc.setCuestionario(c);
        rc.setPregunta(pregunta);
        rc.setNumeroBloque(numeroBloque);
        rc.setItemSeleccionado(null);
        respuestaCuestionarioDAO.save(rc);
    }

    /**
     * Paso 4 y FA 1.C: devuelve el primer bloque que todavía tiene preguntas sin responder.
     */
    @Transactional(readOnly = true)
    public CuestionarioDTO obtenerBloqueActual(Long idCuestionario) {
        Cuestionario c = cuestionarioDisponible(idCuestionario);

        List<RespuestaCuestionario> todas =
                respuestaCuestionarioDAO.findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(idCuestionario);

        if (todas.isEmpty()) {
            throw new IllegalStateException("El cuestionario todavía no fue iniciado.");
        }

        int totalBloques = todas.stream()
                .mapToInt(RespuestaCuestionario::getNumeroBloque)
                .max()
                .orElse(1);

        // Buscar el primer bloque que tenga al menos una respuesta en null
        Integer bloqueActual = todas.stream()
                .filter(rc -> rc.getItemSeleccionado() == null)
                .map(RespuestaCuestionario::getNumeroBloque)
                .findFirst()
                .orElse(totalBloques);

        List<RespuestaCuestionario> delBloque = todas.stream()
                .filter(rc -> Objects.equals(rc.getNumeroBloque(), bloqueActual))
                .toList();

        List<PreguntaDTO> preguntasDTO = new ArrayList<>();
        for (RespuestaCuestionario rc : delBloque) {
            Pregunta p = rc.getPregunta();
            PreguntaDTO pDto = new PreguntaDTO();
            pDto.setId(p.getId().longValue());
            pDto.setNombre(p.getNombre());
            pDto.setEnunciado(p.getEnunciado());
            pDto.setDescripcion(p.getDescripcion());

            List<ItemsRespuesta> items = itemsRespuestaDAO.findByPreguntaIdOrderByOrdenAsc(p.getId());
            List<ItemRespuestaDTO> itemsDTO = new ArrayList<>();
            for (ItemsRespuesta item : items) {
                ItemRespuestaDTO iDto = new ItemRespuestaDTO();
                iDto.setId(item.getId().longValue());
                iDto.setOrden(item.getOrden());
                iDto.setDescripcion(item.getOpcionDeRespuesta().getNombre());
                // La ponderación NO se envía: el candidato no debe conocer el puntaje de cada opción.
                itemsDTO.add(iDto);
            }
            pDto.setRespuestas(itemsDTO);
            preguntasDTO.add(pDto);
        }

        CuestionarioDTO dto = new CuestionarioDTO();
        dto.setIdCuestionario(c.getId());
        dto.setNombrePuesto(c.getEvaluacion().getPuesto().getNombrePuesto());
        dto.setEstado(c.getEstado().name());
        dto.setCantidadPreguntas(todas.size());
        dto.setBloqueActual(bloqueActual);
        dto.setTotalBloques(totalBloques);
        dto.setPreguntas(preguntasDTO);
        return dto;
    }

    /**
     * Pasos 6, 7 y 8 del Diagrama de Secuencia:
     * Guarda las respuestas del bloque actual. Si era el último bloque, calcula puntajes y pasa a COMPLETO.
     * Devuelve true si el cuestionario terminó, o false si quedan más bloques.
     */
    @Transactional
    public boolean guardarRespuestasBloque(Long idCuestionario, Integer numeroBloque, Map<Long, Long> respuestasPorPregunta) {
        Cuestionario c = cuestionarioDisponible(idCuestionario);
        Map<Long, Long> respuestas = (respuestasPorPregunta != null) ? respuestasPorPregunta : Map.of();

        // Solo se puede responder el bloque pendiente: no se vuelve a bloques anteriores ni se saltea ninguno.
        Integer bloquePendiente = respuestaCuestionarioDAO
                .findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(idCuestionario).stream()
                .filter(rc -> rc.getItemSeleccionado() == null)
                .map(RespuestaCuestionario::getNumeroBloque)
                .findFirst()
                .orElse(null);
        if (bloquePendiente == null || !bloquePendiente.equals(numeroBloque)) {
            throw new IllegalArgumentException("El bloque indicado no corresponde al paso actual del cuestionario.");
        }

        List<RespuestaCuestionario> delBloque =
                respuestaCuestionarioDAO.findByCuestionarioIdAndNumeroBloqueOrderByIdAsc(idCuestionario, numeroBloque);

        // CU026 FA 6.A: se informan TODAS las preguntas sin responder.
        List<String> sinResponder = delBloque.stream()
                .filter(rc -> respuestas.get(rc.getPregunta().getId().longValue()) == null)
                .map(rc -> rc.getPregunta().getNombre())
                .toList();
        if (!sinResponder.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe responder todas las preguntas del bloque antes de continuar. Sin responder: "
                            + String.join(", ", sinResponder) + ".");
        }

        Date ahora = new Date();
        for (RespuestaCuestionario rc : delBloque) {
            Long idPregunta = rc.getPregunta().getId().longValue();
            // La opción elegida debe pertenecer a la pregunta (evita falsear el puntaje).
            ItemsRespuesta item = itemsRespuestaDAO.findById(respuestas.get(idPregunta))
                    .filter(i -> i.getPregunta().getId().equals(rc.getPregunta().getId()))
                    .orElseThrow(() -> new IllegalArgumentException("Opción de respuesta inválida."));
            rc.setItemSeleccionado(item);
            rc.setFechaRespuesta(ahora);
            respuestaCuestionarioDAO.save(rc);
        }

        // Verificar si quedan preguntas sin responder en todo el cuestionario
        List<RespuestaCuestionario> todas =
                respuestaCuestionarioDAO.findByCuestionarioIdOrderByNumeroBloqueAscIdAsc(idCuestionario);

        boolean quedanSinResponder = todas.stream().anyMatch(rc -> rc.getItemSeleccionado() == null);

        if (!quedanSinResponder) {
            calcularResultadosYFinalizar(c, todas, ahora);
            return true;
        }
        return false;
    }

    /**
     * Calcula el promedio por competencia (ResultadoCompetencia) y el puntaje general del Cuestionario.
     */
    private void calcularResultadosYFinalizar(Cuestionario c, List<RespuestaCuestionario> todas, Date ahora) {
        Map<Competencia, List<Double>> puntajesPorCompetencia = todas.stream()
                .collect(Collectors.groupingBy(
                        rc -> rc.getPregunta().getFactor().getCompetencia(),
                        Collectors.mapping(rc -> rc.getItemSeleccionado().getPonderacion(), Collectors.toList())
                ));

        double sumaPromedios = 0.0;
        for (Map.Entry<Competencia, List<Double>> entry : puntajesPorCompetencia.entrySet()) {
            double promedioComp = entry.getValue().stream()
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .orElse(0.0);

            ResultadoCompetencia res = new ResultadoCompetencia();
            res.setCuestionario(c);
            res.setCompetencia(entry.getKey());
            res.setPuntajeObtenido(Math.round(promedioComp * 100.0) / 100.0);
            resultadoCompetenciaDAO.save(res);

            sumaPromedios += promedioComp;
        }

        double puntajeGeneral = puntajesPorCompetencia.isEmpty()
                ? 0.0
                : sumaPromedios / puntajesPorCompetencia.size();

        c.setPuntajeObtenido(Math.round(puntajeGeneral * 100.0) / 100.0);
        c.setFechaFin(ahora);
        c.setEstado(TipoEstado.COMPLETO);
        c.setFechaCambioEstado(ahora);
        cuestionarioDAO.save(c);
    }
}
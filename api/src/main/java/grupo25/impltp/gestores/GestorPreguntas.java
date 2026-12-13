package grupo25.impltp.gestores;

import grupo25.impltp.dao.FactorDAO;
import grupo25.impltp.dao.OpcionDeRespuestaDAO;
import grupo25.impltp.dao.PreguntasDAO;
import grupo25.impltp.dao.RespuestaCuestionarioDAO;
import grupo25.impltp.dto.ItemRespuestaDTO;
import grupo25.impltp.dto.PreguntaDTO;
import grupo25.impltp.entidades.Factor;
import grupo25.impltp.entidades.ItemsRespuesta;
import grupo25.impltp.entidades.OpcionDeRespuesta;
import grupo25.impltp.entidades.Pregunta;
import grupo25.impltp.excepciones.ValidacionException;
import grupo25.impltp.gestores.observer.EventoPregunta;
import grupo25.impltp.gestores.observer.ObservablePregunta;
import grupo25.impltp.gestores.observer.ObservadorPregunta;
import grupo25.impltp.gestores.observer.TipoEventoPregunta;
import grupo25.impltp.web.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Rol ObservableConcreto: notifica a sus observadores ante altas, modificaciones y bajas de Preguntas. */
@Service
public class GestorPreguntas extends ObservablePregunta {

    public static final int MAX_NOMBRE = 100;
    public static final int MAX_ENUNCIADO = 255;
    public static final int MAX_DESCRIPCION = 255;
    private static final double SUMA_PONDERACIONES_ESPERADA = 10.0;
    private static final double TOLERANCIA_PONDERACION = 0.0001;

    private final PreguntasDAO preguntasDAO;
    private final FactorDAO factorDAO;
    private final OpcionDeRespuestaDAO opcionDeRespuestaDAO;
    private final RespuestaCuestionarioDAO respuestaCuestionarioDAO;

    public GestorPreguntas(PreguntasDAO preguntasDAO,
                           FactorDAO factorDAO,
                           OpcionDeRespuestaDAO opcionDeRespuestaDAO,
                           RespuestaCuestionarioDAO respuestaCuestionarioDAO,
                           List<ObservadorPregunta> observadores) {
        this.preguntasDAO = preguntasDAO;
        this.factorDAO = factorDAO;
        this.opcionDeRespuestaDAO = opcionDeRespuestaDAO;
        this.respuestaCuestionarioDAO = respuestaCuestionarioDAO;
        if (observadores != null) {
            for (ObservadorPregunta observador : observadores) {
                addObserver(observador);
            }
        }
    }

    @Transactional(readOnly = true)
    public List<PreguntaDTO> buscarPreguntas(String competencia, String factor, String nombre) {
        String comp = (competencia != null) ? competencia.trim() : "";
        String fac = (factor != null) ? factor.trim() : "";
        String nom = (nombre != null) ? nombre.trim() : "";

        List<Pregunta> encontradas = preguntasDAO.buscarPorCriterio(comp, fac, nom);
        List<PreguntaDTO> resultado = new ArrayList<>();

        for (Pregunta p : encontradas) {
            resultado.add(aDTO(p, false));
        }

        return resultado;
    }

    /**
     * CU022 (Paso 1): obtiene una pregunta activa por ID junto con sus ítems de respuesta ordenados.
     */
    @Transactional(readOnly = true)
    public PreguntaDTO obtenerPreguntaPorId(Long idPregunta) {
        Pregunta pregunta = buscarPreguntaActiva(idPregunta);
        return aDTO(pregunta, true);
    }

    /**
     * CU021 – Dar de alta Pregunta.
     * Valida campos obligatorios (2.A), longitudes máximas (2.B), ponderaciones (suma = 10, valores >= 0),
     * existencia del factor y opciones, y unicidad por nombre y enunciado dentro del factor (2.C).
     */
    @Transactional
    public PreguntaDTO darAltaPregunta(PreguntaDTO dto, String usuario) {
        Long idFactor = dto != null ? dto.getIdFactor() : null;
        String nombre = normalizar(dto != null ? dto.getNombre() : null);
        String enunciado = normalizar(dto != null ? dto.getEnunciado() : null);
        String descripcion = normalizar(dto != null ? dto.getDescripcion() : null);
        List<ItemRespuestaDTO> respuestas = (dto != null && dto.getRespuestas() != null)
                ? dto.getRespuestas()
                : List.of();

        validarObligatorios(idFactor, true, nombre, enunciado, respuestas);
        validarLongitudes(nombre, enunciado, descripcion);
        validarPonderaciones(respuestas);

        Factor factor = factorDAO.findById(idFactor)
                .filter(f -> !Boolean.TRUE.equals(f.getEliminado()))
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El factor seleccionado no existe o fue eliminado."));

        boolean nombreExiste = preguntasDAO.existsByFactorIdAndNombreIgnoreCaseAndEliminadoFalse(idFactor, nombre);
        boolean enunciadoExiste = preguntasDAO.existsByFactorIdAndEnunciadoIgnoreCaseAndEliminadoFalse(idFactor, enunciado);
        validarUnicidad(nombreExiste, enunciadoExiste);

        List<ItemRespuestaDTO> ordenadas = ordenarRespuestas(respuestas);
        Map<Integer, OpcionDeRespuesta> opcionesResueltas = resolverOpcionesActivas(ordenadas);

        Pregunta nuevaPregunta = new Pregunta();
        nuevaPregunta.setNombre(nombre);
        nuevaPregunta.setEnunciado(enunciado);
        nuevaPregunta.setDescripcion(descripcion.isEmpty() ? null : descripcion);
        nuevaPregunta.setFactor(factor);
        nuevaPregunta.setEliminado(false);

        int ordenSecuencial = 1;
        for (ItemRespuestaDTO itemDto : ordenadas) {
            int idOpcionInt = resolverIdOpcion(itemDto).intValue();
            ItemsRespuesta item = new ItemsRespuesta();
            item.setOrden(itemDto.getOrden() != null && itemDto.getOrden() > 0 ? itemDto.getOrden() : ordenSecuencial);
            item.setPonderacion(itemDto.getPonderacion());
            item.setOpcionDeRespuesta(opcionesResueltas.get(idOpcionInt));
            nuevaPregunta.agregarItemRespuesta(item);
            ordenSecuencial++;
        }

        Pregunta guardada = preguntasDAO.save(nuevaPregunta);
        notificarEvento(TipoEventoPregunta.ALTA, usuario, guardada);

        return aDTO(guardada, true);
    }

    /**
     * CU022 – Modificar Pregunta.
     * Mantiene Competencia y Factor en solo lectura; valida omisiones (2.A), longitudes (2.B),
     * ponderaciones (>= 0 y suma = 10), existencia de opciones activas y unicidad excluyendo la propia pregunta (2.C).
     */
    @Transactional
    public PreguntaDTO modificarPregunta(Long idPregunta, PreguntaDTO dto, String usuario) {
        Pregunta pregunta = buscarPreguntaActiva(idPregunta);

        String nombre = normalizar(dto != null ? dto.getNombre() : null);
        String enunciado = normalizar(dto != null ? dto.getEnunciado() : null);
        String descripcion = normalizar(dto != null ? dto.getDescripcion() : null);
        List<ItemRespuestaDTO> respuestas = (dto != null && dto.getRespuestas() != null)
                ? dto.getRespuestas()
                : List.of();

        // Flujos 2.A, 2.B y validación de ponderaciones
        validarObligatorios(null, false, nombre, enunciado, respuestas);
        validarLongitudes(nombre, enunciado, descripcion);
        validarPonderaciones(respuestas);

        // Flujo 2.C + Observación (1): unicidad en la misma competencia y factor excluyendo la propia pregunta
        Long idFactor = pregunta.getFactor() != null ? pregunta.getFactor().getId() : null;
        if (idFactor != null) {
            boolean nombreExiste = preguntasDAO.existsByFactorIdAndNombreIgnoreCaseAndEliminadoFalseAndIdNot(
                    idFactor, nombre, pregunta.getId());
            boolean enunciadoExiste = preguntasDAO.existsByFactorIdAndEnunciadoIgnoreCaseAndEliminadoFalseAndIdNot(
                    idFactor, enunciado, pregunta.getId());
            validarUnicidad(nombreExiste, enunciadoExiste);
        }

        List<ItemRespuestaDTO> ordenadas = ordenarRespuestas(respuestas);
        Map<Integer, OpcionDeRespuesta> opcionesResueltas = resolverOpcionesActivas(ordenadas);

        // Actualización de campos editables (Competencia y Factor no se modifican)
        pregunta.setNombre(nombre);
        pregunta.setEnunciado(enunciado);
        pregunta.setDescripcion(descripcion.isEmpty() ? null : descripcion);

        if (pregunta.getItemsRespuesta() == null) {
            pregunta.setItemsRespuesta(new ArrayList<>());
        }

        Map<Integer, ItemsRespuesta> existentesPorOpcion = new HashMap<>();
        for (ItemsRespuesta existente : pregunta.getItemsRespuesta()) {
            if (existente.getOpcionDeRespuesta() != null && existente.getOpcionDeRespuesta().getId() != null) {
                existentesPorOpcion.put(existente.getOpcionDeRespuesta().getId(), existente);
            }
        }

        Set<Integer> idsOpcionesNuevas = opcionesResueltas.keySet();
        validarQueNoSeQuitenOpcionesYaRespondidas(pregunta, idsOpcionesNuevas);
        pregunta.getItemsRespuesta().removeIf(item ->
                item.getOpcionDeRespuesta() == null
                        || item.getOpcionDeRespuesta().getId() == null
                        || !idsOpcionesNuevas.contains(item.getOpcionDeRespuesta().getId()));

        int ordenSecuencial = 1;
        for (ItemRespuestaDTO itemDto : ordenadas) {
            int idOpcionInt = resolverIdOpcion(itemDto).intValue();
            int ordenFinal = (itemDto.getOrden() != null && itemDto.getOrden() > 0)
                    ? itemDto.getOrden()
                    : ordenSecuencial;
            OpcionDeRespuesta opcion = opcionesResueltas.get(idOpcionInt);

            ItemsRespuesta existente = existentesPorOpcion.get(idOpcionInt);
            if (existente != null) {
                existente.setOrden(ordenFinal);
                existente.setPonderacion(itemDto.getPonderacion());
                existente.setOpcionDeRespuesta(opcion);
            } else {
                ItemsRespuesta nuevo = new ItemsRespuesta();
                nuevo.setOrden(ordenFinal);
                nuevo.setPonderacion(itemDto.getPonderacion());
                nuevo.setOpcionDeRespuesta(opcion);
                pregunta.agregarItemRespuesta(nuevo);
            }
            ordenSecuencial++;
        }

        Pregunta guardada = preguntasDAO.save(pregunta);
        notificarEvento(TipoEventoPregunta.MODIFICACION, usuario, guardada);

        return aDTO(guardada, true);
    }

    /**
     * Quitar una opción borra su ítem; si algún cuestionario ya lo eligió, el borrado rompería el historial
     * (y la base lo rechazaría con un error de clave foránea), así que se informa antes con un 409.
     */
    private void validarQueNoSeQuitenOpcionesYaRespondidas(Pregunta pregunta, Set<Integer> idsOpcionesNuevas) {
        for (ItemsRespuesta item : pregunta.getItemsRespuesta()) {
            boolean seQuita = item.getOpcionDeRespuesta() == null
                    || item.getOpcionDeRespuesta().getId() == null
                    || !idsOpcionesNuevas.contains(item.getOpcionDeRespuesta().getId());
            if (seQuita && item.getId() != null && respuestaCuestionarioDAO.existsByItemSeleccionadoId(item.getId())) {
                String nombre = item.getOpcionDeRespuesta() != null ? item.getOpcionDeRespuesta().getNombre() : "";
                throw new IllegalStateException("No se puede quitar la opción de respuesta " + nombre
                        + " porque ya fue elegida en cuestionarios de candidatos.");
            }
        }
    }

    @Transactional
    public Optional<String> darBajaPregunta(Long idPregunta, String usuario) {
        if (idPregunta == null) {
            return Optional.empty();
        }

        Optional<Pregunta> encontrada = preguntasDAO.findById(idPregunta.intValue());
        // CU023 (precondición): la pregunta debe existir; una ya eliminada se trata como inexistente.
        if (encontrada.isEmpty() || Boolean.TRUE.equals(encontrada.get().getEliminado())) {
            return Optional.empty();
        }

        Pregunta pregunta = encontrada.get();
        pregunta.setEliminado(true);
        preguntasDAO.save(pregunta);
        notificarEvento(TipoEventoPregunta.BAJA, usuario, pregunta);

        return Optional.ofNullable(pregunta.getNombre());
    }

    private void notificarEvento(TipoEventoPregunta tipo, String usuario, Pregunta pregunta) {
        setChanged();
        notifyObservers(new EventoPregunta(tipo, usuario, pregunta.getId(), pregunta.getNombre()));
    }

    private Pregunta buscarPreguntaActiva(Long idPregunta) {
        if (idPregunta == null) {
            throw new RecursoNoEncontradoException("La pregunta no existe o fue eliminada.");
        }
        return preguntasDAO.findById(idPregunta.intValue())
                .filter(p -> !Boolean.TRUE.equals(p.getEliminado()))
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La pregunta no existe o fue eliminada."));
    }

    private void validarObligatorios(Long idFactor,
                                     boolean exigirFactor,
                                     String nombre,
                                     String enunciado,
                                     List<ItemRespuestaDTO> respuestas) {
        List<String> omisiones = new ArrayList<>();
        if (exigirFactor && idFactor == null) {
            omisiones.add("Debe seleccionar una competencia y un factor.");
        }
        if (nombre.isEmpty()) {
            omisiones.add("Debe ingresar el nombre de la pregunta.");
        }
        if (enunciado.isEmpty()) {
            omisiones.add("Debe ingresar la pregunta.");
        }
        if (respuestas.isEmpty()) {
            omisiones.add("Debe seleccionar al menos una opción de respuesta.");
        } else {
            boolean faltaOpcion = respuestas.stream().anyMatch(i -> resolverIdOpcion(i) == null);
            boolean faltaPonderacion = respuestas.stream().anyMatch(i -> i == null || i.getPonderacion() == null);
            if (faltaOpcion) {
                omisiones.add("Todas las filas de opciones de respuesta deben tener una opción válida.");
            }
            if (faltaPonderacion) {
                omisiones.add("Debe ingresar la ponderación de todas las opciones de respuesta.");
            }
        }
        if (!omisiones.isEmpty()) {
            throw new ValidacionException("Debe completar todos los campos obligatorios.", omisiones);
        }
    }

    private void validarLongitudes(String nombre, String enunciado, String descripcion) {
        List<String> excesos = new ArrayList<>();
        if (nombre.length() > MAX_NOMBRE) {
            excesos.add("El nombre de la pregunta no puede superar los " + MAX_NOMBRE + " caracteres.");
        }
        if (enunciado.length() > MAX_ENUNCIADO) {
            excesos.add("La pregunta no puede superar los " + MAX_ENUNCIADO + " caracteres.");
        }
        if (descripcion.length() > MAX_DESCRIPCION) {
            excesos.add("La descripción no puede superar los " + MAX_DESCRIPCION + " caracteres.");
        }
        if (!excesos.isEmpty()) {
            throw new ValidacionException("Algunos campos exceden la longitud máxima permitida.", excesos);
        }
    }

    private void validarPonderaciones(List<ItemRespuestaDTO> respuestas) {
        List<String> erroresPonderacion = new ArrayList<>();
        Set<Long> opcionesUsadas = new HashSet<>();
        double suma = 0.0;
        for (ItemRespuestaDTO item : respuestas) {
            Long idOpcion = resolverIdOpcion(item);
            if (!opcionesUsadas.add(idOpcion)) {
                erroresPonderacion.add("No se puede repetir la misma opción de respuesta en la pregunta.");
                break;
            }
        }
        for (ItemRespuestaDTO item : respuestas) {
            double pond = item.getPonderacion();
            if (Double.isNaN(pond) || Double.isInfinite(pond) || pond < 0) {
                erroresPonderacion.add("Las ponderaciones deben ser siempre 0 o positivas.");
                break;
            }
            suma += pond;
        }
        if (erroresPonderacion.isEmpty() && Math.abs(suma - SUMA_PONDERACIONES_ESPERADA) > TOLERANCIA_PONDERACION) {
            erroresPonderacion.add("La suma de las ponderaciones de las opciones de respuesta debe ser igual a 10 puntos.");
        }
        if (!erroresPonderacion.isEmpty()) {
            throw new ValidacionException("Error en las ponderaciones de las opciones de respuesta.", erroresPonderacion);
        }
    }

    private void validarUnicidad(boolean nombreExiste, boolean enunciadoExiste) {
        if (nombreExiste && enunciadoExiste) {
            throw new IllegalStateException(
                    "Ya existe una pregunta con el nombre y el enunciado ingresados para la competencia y factor seleccionados.");
        }
        if (nombreExiste) {
            throw new IllegalStateException(
                    "Ya existe una pregunta con el nombre ingresado para la competencia y factor seleccionados.");
        }
        if (enunciadoExiste) {
            throw new IllegalStateException(
                    "Ya existe una pregunta con el enunciado ingresado para la competencia y factor seleccionados.");
        }
    }

    private List<ItemRespuestaDTO> ordenarRespuestas(List<ItemRespuestaDTO> respuestas) {
        List<ItemRespuestaDTO> ordenadas = new ArrayList<>(respuestas);
        ordenadas.sort(Comparator.comparing(i -> i.getOrden() != null ? i.getOrden() : Integer.MAX_VALUE));
        return ordenadas;
    }

    private Map<Integer, OpcionDeRespuesta> resolverOpcionesActivas(List<ItemRespuestaDTO> ordenadas) {
        Map<Integer, OpcionDeRespuesta> resueltas = new HashMap<>();
        for (ItemRespuestaDTO itemDto : ordenadas) {
            int idOpcionInt = resolverIdOpcion(itemDto).intValue();
            OpcionDeRespuesta opcion = opcionDeRespuestaDAO.findById(idOpcionInt)
                    .filter(o -> !Boolean.TRUE.equals(o.getEliminado()))
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "Una de las opciones de respuesta seleccionadas no existe o fue eliminada."));
            resueltas.put(idOpcionInt, opcion);
        }
        return resueltas;
    }

    private Long resolverIdOpcion(ItemRespuestaDTO item) {
        // El id del ítem (ItemRespuestaDTO.id) NO es el de la opción: no se usa como reemplazo.
        return item == null ? null : item.getIdOpcionRespuesta();
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase();
    }

    private PreguntaDTO aDTO(Pregunta p, boolean incluirRespuestas) {
        PreguntaDTO dto = new PreguntaDTO();
        dto.setId(p.getId() != null ? p.getId().longValue() : null);
        dto.setNombre(p.getNombre());
        dto.setEnunciado(p.getEnunciado());
        dto.setDescripcion(p.getDescripcion());

        Factor f = p.getFactor();
        if (f != null) {
            dto.setIdFactor(f.getId());
            dto.setNombreFactor(f.getNombre());
            if (f.getCompetencia() != null) {
                dto.setNombreCompetencia(f.getCompetencia().getNombre());
            }
        }

        if (incluirRespuestas && p.getItemsRespuesta() != null) {
            List<ItemRespuestaDTO> items = p.getItemsRespuesta().stream()
                    .sorted(Comparator.comparing(ItemsRespuesta::getOrden, Comparator.nullsLast(Comparator.naturalOrder())))
                    .map(item -> {
                        ItemRespuestaDTO iDto = new ItemRespuestaDTO();
                        iDto.setId(item.getId() != null ? item.getId().longValue() : null);
                        iDto.setOrden(item.getOrden());
                        iDto.setPonderacion(item.getPonderacion());
                        if (item.getOpcionDeRespuesta() != null) {
                            iDto.setIdOpcionRespuesta(item.getOpcionDeRespuesta().getId() != null
                                    ? item.getOpcionDeRespuesta().getId().longValue()
                                    : null);
                            iDto.setDescripcion(item.getOpcionDeRespuesta().getNombre());
                        }
                        return iDto;
                    })
                    .toList();
            dto.setRespuestas(items);
        }

        return dto;
    }
}
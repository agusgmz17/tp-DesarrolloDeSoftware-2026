package grupo25.impltp.gestores;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.security.SecureRandom;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
import grupo25.impltp.dto.PuestoDTO;
import grupo25.impltp.entidades.Candidato;
import grupo25.impltp.entidades.Competencia;
import grupo25.impltp.entidades.Cuestionario;
import grupo25.impltp.entidades.Evaluacion;
import grupo25.impltp.entidades.Puesto;
import grupo25.impltp.entidades.PuestoCompetencia;
import grupo25.impltp.entidades.TipoEstado;

/**
 * CU025 – Evaluar candidatos. Sin estado: el carrito de "candidatos a evaluar" vive en el cliente y
 * cada operación recibe todo lo que necesita y lo vuelve a validar, de modo que dos consultores
 * pueden evaluar a la vez y el servidor nunca confía en lo que validó una llamada anterior.
 */
@Service
public class GestorEvaluacion {

    private static final String LETRAS = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String DIGITOS = "23456789";
    private static final int LARGO_CLAVE = 8;
    /** Letras y dígitos, 8 caracteres (requerimiento especial del CU). */
    private static final Pattern FORMATO_CLAVE = Pattern.compile("^(?=.*[A-Z])(?=.*[0-9])[A-Z0-9]{8}$");
    private static final DateTimeFormatter FORMATO_FECHA_ARCHIVO = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm");
    private static final List<TipoEstado> ESTADOS_NO_REEVALUABLES = List.of(TipoEstado.ACTIVO, TipoEstado.EN_PROCESO);

    private final SecureRandom random = new SecureRandom();

    private final PuestoDAO puestoDAO;
    private final PuestoCompetenciaDAO puestoCompetenciaDAO;
    private final CandidatosDAO candidatosDAO;
    private final EvaluacionDAO evaluacionDAO;
    private final CuestionarioDAO cuestionarioDAO;
    private final FactorDAO factorDAO;
    private final PreguntasDAO preguntasDAO;

    public GestorEvaluacion(PuestoDAO puestoDAO,
                            PuestoCompetenciaDAO puestoCompetenciaDAO,
                            CandidatosDAO candidatosDAO,
                            EvaluacionDAO evaluacionDAO,
                            CuestionarioDAO cuestionarioDAO,
                            FactorDAO factorDAO,
                            PreguntasDAO preguntasDAO) {
        this.puestoDAO = puestoDAO;
        this.puestoCompetenciaDAO = puestoCompetenciaDAO;
        this.candidatosDAO = candidatosDAO;
        this.evaluacionDAO = evaluacionDAO;
        this.cuestionarioDAO = cuestionarioDAO;
        this.factorDAO = factorDAO;
        this.preguntasDAO = preguntasDAO;
    }

    /**
     * Pasos 4.A y 6: valida los candidatos elegidos.
     *
     * @return los candidatos, en el orden pedido y sin repetidos
     * @throws IllegalArgumentException (4.A) si no se eligió ninguno, o alguno no existe
     * @throws IllegalStateException    (6.A) si alguno tiene un cuestionario activo o en proceso
     */
    @Transactional(readOnly = true)
    public List<CandidatoDTO> validarCandidatos(List<String> nrosCandidato) {
        return candidatosAEvaluar(nrosCandidato).stream().map(GestorCandidatos::aDto).toList();
    }

    /** Paso 8: puestos disponibles (con su empresa) para elegir la función a evaluar. */
    @Transactional(readOnly = true)
    public List<PuestoDTO> listarPuestos() {
        return puestoDAO.findByEliminadoFalseOrderByNombrePuestoAsc().stream().map(GestorEvaluacion::puestoADto).toList();
    }

    /**
     * Pasos 9 y 9.A: competencias del puesto con su ponderación requerida.
     *
     * @throws IllegalArgumentException si el puesto no existe
     * @throws IllegalStateException    (9.A) si el puesto no tiene competencias, o alguna no puede
     *                                  evaluarse (no tiene al menos un factor con 2 preguntas vigentes)
     */
    @Transactional(readOnly = true)
    public List<PuestoCompetenciaDTO> consultarCompetencias(Long idPuesto) {
        Puesto puesto = puestoVigente(idPuesto);
        List<PuestoCompetencia> asociaciones = competenciasDe(puesto);

        List<String> noEvaluables = asociaciones.stream()
                .map(PuestoCompetencia::getCompetencia)
                .filter(c -> !esEvaluable(c))
                .map(Competencia::getNombre)
                .toList();
        if (!noEvaluables.isEmpty()) {
            throw new IllegalStateException("Las siguientes competencias no pueden ser evaluadas porque no poseen "
                    + "al menos un factor con 2 o más preguntas: " + String.join(", ", noEvaluables) + ".");
        }

        return asociaciones.stream().map(pc -> {
            PuestoCompetenciaDTO dto = new PuestoCompetenciaDTO();
            dto.setIdCompetencia(pc.getCompetencia().getId());
            dto.setNombreCompetencia(pc.getCompetencia().getNombre());
            dto.setPonderacionRequerida(pc.getPonderacionRequerida());
            return dto;
        }).toList();
    }

    /**
     * Paso 11: genera una clave de ingreso aleatoria por candidato. NO guarda nada; el cliente las
     * muestra y las devuelve al finalizar.
     */
    @Transactional(readOnly = true)
    public List<CandidatoClaveDTO> generarClaves(Long idPuesto, List<String> nrosCandidato) {
        List<Candidato> candidatos = candidatosAEvaluar(nrosCandidato);
        consultarCompetencias(idPuesto);

        Set<String> usadas = new HashSet<>();
        List<CandidatoClaveDTO> resultado = new ArrayList<>();
        for (Candidato c : candidatos) {
            String clave;
            do {
                clave = generarClave();
            } while (!usadas.add(clave));
            resultado.add(aClaveDto(c, clave));
        }
        return resultado;
    }

    /**
     * Pasos 12-13: crea la evaluación con un cuestionario ACTIVO por candidato. Todo se valida de
     * nuevo (candidatos, puesto, competencias y formato/unicidad de las claves).
     *
     * @throws IllegalArgumentException si falta el puesto o los candidatos, o una clave es inválida
     * @throws IllegalStateException    si cambió algo desde que se mostraron las claves (candidato con
     *                                  cuestionario vigente, competencia no evaluable)
     */
    @Transactional
    public EvaluacionGeneradaDTO generarEvaluacion(Long idPuesto, List<ClaveCandidatoDTO> claves) {
        if (claves == null || claves.isEmpty()) {
            throw new IllegalArgumentException("Se debe seleccionar UNO o MÁS candidatos");
        }
        Map<String, String> clavePorCandidato = new java.util.LinkedHashMap<>();
        Set<String> clavesVistas = new HashSet<>();
        for (ClaveCandidatoDTO c : claves) {
            if (c == null || c.nroCandidato() == null || clavePorCandidato.containsKey(c.nroCandidato())) {
                throw new IllegalArgumentException("La lista de candidatos es inválida.");
            }
            if (c.claveIngreso() == null || !FORMATO_CLAVE.matcher(c.claveIngreso()).matches()) {
                throw new IllegalArgumentException("Las claves de ingreso deben tener 8 caracteres entre letras y dígitos.");
            }
            if (!clavesVistas.add(c.claveIngreso())) {
                throw new IllegalArgumentException("Las claves de ingreso no pueden repetirse.");
            }
            clavePorCandidato.put(c.nroCandidato(), c.claveIngreso());
        }

        List<Candidato> candidatos = candidatosAEvaluar(new ArrayList<>(clavePorCandidato.keySet()));
        Puesto puesto = puestoVigente(idPuesto);
        consultarCompetencias(idPuesto);

        Date ahora = new Date();
        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setPuesto(puesto);
        evaluacion.setFechaCreacion(ahora);

        List<CandidatoClaveDTO> resultado = new ArrayList<>();
        for (Candidato candidato : candidatos) {
            String clave = clavePorCandidato.get(candidato.getNroCandidato());
            Cuestionario cuestionario = new Cuestionario();
            cuestionario.setEvaluacion(evaluacion);
            cuestionario.setCandidato(candidato);
            cuestionario.setClaveIngreso(clave);
            cuestionario.setFechaCreacion(ahora);
            cuestionario.setFechaCambioEstado(ahora);
            cuestionario.setCantidadAccesos(0);
            cuestionario.setEstado(TipoEstado.ACTIVO);
            evaluacion.getCuestionarios().add(cuestionario);
            resultado.add(aClaveDto(candidato, clave));
        }

        Evaluacion guardada = evaluacionDAO.save(evaluacion);
        return new EvaluacionGeneradaDTO(guardada.getId(), resultado);
    }

    /**
     * Pasos 14-17: planilla Excel con los candidatos de la evaluación y sus claves. Se nombra
     * {@code aaaa-mm-dd-hh-mm-NombreFunción.xls}.
     *
     * @throws IllegalArgumentException si la evaluación no existe
     */
    @Transactional
    public ArchivoExcelDTO exportarExcel(Long idEvaluacion) {
        return exportarExcel(idEvaluacion, LocalDateTime.now());
    }

    ArchivoExcelDTO exportarExcel(Long idEvaluacion, LocalDateTime momento) {
        Evaluacion evaluacion = evaluacionDAO.findById(idEvaluacion)
                .orElseThrow(() -> new IllegalArgumentException("La evaluación indicada no existe."));

        String nombre = momento.format(FORMATO_FECHA_ARCHIVO) + "-"
                + nombreParaArchivo(evaluacion.getPuesto() != null ? evaluacion.getPuesto().getNombrePuesto() : null) + ".xls";

        List<Cuestionario> cuestionarios = evaluacion.getCuestionarios().stream()
                .sorted(Comparator
                        .comparing((Cuestionario q) -> textoOrdenable(q.getCandidato() != null ? q.getCandidato().getApellido() : null))
                        .thenComparing(q -> textoOrdenable(q.getCandidato() != null ? q.getCandidato().getNombre() : null)))
                .toList();

        try (Workbook libro = new HSSFWorkbook(); ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            Sheet hoja = libro.createSheet("Candidatos_Claves");
            String[] titulos = {"Apellido", "Nombre", "Tipo Documento", "Nro Documento", "Clave de Ingreso"};
            Row encabezado = hoja.createRow(0);
            for (int i = 0; i < titulos.length; i++) {
                encabezado.createCell(i).setCellValue(titulos[i]);
                hoja.setColumnWidth(i, 20 * 256);
            }
            int fila = 1;
            for (Cuestionario q : cuestionarios) {
                Candidato c = q.getCandidato();
                Row row = hoja.createRow(fila++);
                row.createCell(0).setCellValue(vacioSiNull(c != null ? c.getApellido() : null));
                row.createCell(1).setCellValue(vacioSiNull(c != null ? c.getNombre() : null));
                row.createCell(2).setCellValue(vacioSiNull(c != null ? c.getTipoDocumento() : null));
                row.createCell(3).setCellValue(vacioSiNull(c != null ? c.getNroDocumento() : null));
                row.createCell(4).setCellValue(vacioSiNull(q.getClaveIngreso()));
            }
            libro.write(salida);

            evaluacion.setNombreArchivoExcel(nombre);
            evaluacionDAO.save(evaluacion);
            return new ArchivoExcelDTO(nombre, salida.toByteArray());
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo generar el archivo Excel.", e);
        }
    }

    // ---------- reglas internas ----------

    private List<Candidato> candidatosAEvaluar(List<String> nrosCandidato) {
        if (nrosCandidato == null || nrosCandidato.isEmpty()) {
            throw new IllegalArgumentException("Se debe seleccionar UNO o MÁS candidatos");
        }
        List<String> nros = new ArrayList<>(new LinkedHashSet<>(nrosCandidato));
        Map<String, Candidato> porNro = candidatosDAO.findAllById(nros).stream()
                .filter(c -> !Boolean.TRUE.equals(c.getEliminado()))
                .collect(Collectors.toMap(Candidato::getNroCandidato, Function.identity()));
        List<String> inexistentes = nros.stream().filter(n -> !porNro.containsKey(n)).toList();
        if (!inexistentes.isEmpty()) {
            throw new IllegalArgumentException("Los siguientes candidatos no existen: " + String.join(", ", inexistentes) + ".");
        }

        Set<String> conCuestionarioVigente = cuestionarioDAO
                .findByCandidatoNroCandidatoInAndEstadoIn(nros, ESTADOS_NO_REEVALUABLES).stream()
                .map(q -> q.getCandidato().getNroCandidato())
                .collect(Collectors.toSet());
        if (!conCuestionarioVigente.isEmpty()) {
            String quienes = nros.stream()
                    .filter(conCuestionarioVigente::contains)
                    .map(n -> nombreCompleto(porNro.get(n)))
                    .collect(Collectors.joining(", "));
            throw new IllegalStateException("Los siguientes candidatos poseen cuestionarios activos o en proceso y no "
                    + "pueden ser evaluados nuevamente: " + quienes + ".");
        }
        return nros.stream().map(porNro::get).toList();
    }

    private Puesto puestoVigente(Long idPuesto) {
        if (idPuesto == null) {
            throw new IllegalArgumentException("Se debe seleccionar una función o puesto");
        }
        return puestoDAO.findById(idPuesto)
                .filter(p -> !Boolean.TRUE.equals(p.getEliminado()))
                .orElseThrow(() -> new IllegalArgumentException("El puesto seleccionado no existe."));
    }

    private List<PuestoCompetencia> competenciasDe(Puesto puesto) {
        List<PuestoCompetencia> asociaciones = puestoCompetenciaDAO.findByPuestoId(puesto.getId()).stream()
                .filter(pc -> pc.getCompetencia() != null)
                .toList();
        if (asociaciones.isEmpty()) {
            throw new IllegalStateException("El puesto seleccionado no tiene competencias asociadas.");
        }
        return asociaciones;
    }

    /** Evaluable = tiene al menos un factor vigente con 2 o más preguntas vigentes (se sortean 2 por factor). */
    private boolean esEvaluable(Competencia competencia) {
        return factorDAO.findByCompetenciaIdAndEliminadoFalseOrderByNroOrdenAsc(competencia.getId()).stream()
                .anyMatch(f -> preguntasDAO.findByFactorIdAndEliminadoFalse(f.getId()).size() >= 2);
    }

    /** 8 caracteres aleatorios que incluyen al menos una letra y un dígito. */
    String generarClave() {
        String todos = LETRAS + DIGITOS;
        String clave;
        do {
            StringBuilder sb = new StringBuilder(LARGO_CLAVE);
            for (int i = 0; i < LARGO_CLAVE; i++) {
                sb.append(todos.charAt(random.nextInt(todos.length())));
            }
            clave = sb.toString();
        } while (!FORMATO_CLAVE.matcher(clave).matches());
        return clave;
    }

    private static CandidatoClaveDTO aClaveDto(Candidato c, String clave) {
        return new CandidatoClaveDTO(c.getNroCandidato(), c.getApellido(), c.getNombre(),
                c.getTipoDocumento(), c.getNroDocumento(), clave);
    }

    private static PuestoDTO puestoADto(Puesto p) {
        PuestoDTO dto = new PuestoDTO();
        dto.setId(p.getId());
        dto.setCodigo(p.getCodigo());
        dto.setNombrePuesto(p.getNombrePuesto());
        dto.setDescripcion(p.getDescripcion());
        dto.setEmpresa(p.getEmpresa() != null ? p.getEmpresa().getRazonSocial() : "");
        return dto;
    }

    private static String nombreCompleto(Candidato c) {
        return (vacioSiNull(c.getApellido()) + " " + vacioSiNull(c.getNombre())).trim() + " (" + c.getNroCandidato() + ")";
    }

    /** "Analista de Datos" → "Analista_de_Datos"; sin acentos ni caracteres no válidos en nombres de archivo. */
    static String nombreParaArchivo(String nombreFuncion) {
        if (nombreFuncion == null || nombreFuncion.isBlank()) {
            return "Funcion";
        }
        String sinAcentos = Normalizer.normalize(nombreFuncion.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String limpio = sinAcentos.replaceAll("[^A-Za-z0-9]+", "_").replaceAll("^_+|_+$", "");
        return limpio.isEmpty() ? "Funcion" : limpio;
    }

    private static String textoOrdenable(String texto) {
        if (texto == null) {
            return "";
        }
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase();
    }

    private static String vacioSiNull(String texto) {
        return texto == null ? "" : texto;
    }
}

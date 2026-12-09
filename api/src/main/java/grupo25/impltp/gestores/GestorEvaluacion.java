package grupo25.impltp.gestores;

import grupo25.impltp.dao.*;
import grupo25.impltp.dto.*;
import grupo25.impltp.entidades.*;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.util.*;

@Service
public class GestorEvaluacion {

    private static final String CARACTERES_CLAVE = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final SecureRandom random = new SecureRandom();

    private final PuestoDAO puestoDAO;
    private final PuestoCompetenciaDAO puestoCompetenciaDAO;
    private final CandidatosDAO candidatosDAO;
    private final EvaluacionDAO evaluacionDAO;
    private final CuestionarioDAO cuestionarioDAO;
    private final FactorDAO factorDAO;
    private final PreguntasDAO preguntasDAO;

    private List<CandidatoAEvaluarDTO> candidatosSeleccionados = new ArrayList<>();
    private Long idPuestoSeleccionado;
    private List<CandidatoClaveDTO> candidatosConClaves = new ArrayList<>();
    private Long idUltimaEvaluacion;

    public GestorEvaluacion(
            PuestoDAO puestoDAO,
            PuestoCompetenciaDAO puestoCompetenciaDAO,
            CandidatosDAO candidatosDAO,
            EvaluacionDAO evaluacionDAO,
            CuestionarioDAO cuestionarioDAO,
            FactorDAO factorDAO,
            PreguntasDAO preguntasDAO
    ) {
        this.puestoDAO = puestoDAO;
        this.puestoCompetenciaDAO = puestoCompetenciaDAO;
        this.candidatosDAO = candidatosDAO;
        this.evaluacionDAO = evaluacionDAO;
        this.cuestionarioDAO = cuestionarioDAO;
        this.factorDAO = factorDAO;
        this.preguntasDAO = preguntasDAO;
    }

    public List<CandidatoAEvaluarDTO> validarCuestionariosActivos(List<CandidatoDTO> candidatos) {
        List<CandidatoAEvaluarDTO> resultado = new ArrayList<>();
        if (candidatos == null) {
            return resultado;
        }

        List<Cuestionario> todos = cuestionarioDAO.findAll();

        for (CandidatoDTO c : candidatos) {
            boolean tieneActivoOEnProceso = false;
            if (c.getNroCandidato() != null && !c.getNroCandidato().isBlank()) {
                tieneActivoOEnProceso = todos.stream().anyMatch(q ->
                        q.getCandidato() != null
                                && c.getNroCandidato().equals(q.getCandidato().getNroCandidato())
                                && (q.getEstado() == TipoEstado.ACTIVO || q.getEstado() == TipoEstado.EN_PROCESO)
                );
            }

            resultado.add(new CandidatoAEvaluarDTO(
                    c.getNroCandidato(),
                    c.getApellido(),
                    c.getNombre(),
                    c.getTipoDocumento(),
                    c.getNroDocumento(),
                    !tieneActivoOEnProceso
            ));
        }

        this.candidatosSeleccionados = resultado;
        return resultado;
    }

    public List<PuestoCompetenciaDTO> seleccionarPuesto(Long idPuesto) {
        this.idPuestoSeleccionado = idPuesto;
        List<PuestoCompetenciaDTO> listaDTO = new ArrayList<>();
        if (idPuesto == null) {
            return listaDTO;
        }

        List<PuestoCompetencia> asociaciones = puestoCompetenciaDAO.findAll().stream()
                .filter(pc -> pc.getPuesto() != null && idPuesto.equals(pc.getPuesto().getId()))
                .toList();

        for (PuestoCompetencia pc : asociaciones) {
            Competencia comp = pc.getCompetencia();
            PuestoCompetenciaDTO dto = new PuestoCompetenciaDTO();
            if (comp != null) {
                dto.setIdCompetencia(comp.getId());
                dto.setNombreCompetencia(comp.getNombre());
            }
            dto.setPonderacionRequerida(pc.getPonderacionRequerida());
            listaDTO.add(dto);
        }

        return listaDTO;
    }

    public List<String> validarCondicionesCompetencias(Long idPuesto) {
        List<String> invalidas = new ArrayList<>();
        if (idPuesto == null) {
            return invalidas;
        }

        List<PuestoCompetencia> asociaciones = puestoCompetenciaDAO.findAll().stream()
                .filter(pc -> pc.getPuesto() != null && idPuesto.equals(pc.getPuesto().getId()))
                .toList();

        List<Factor> todosFactores = factorDAO.findAll();
        List<Pregunta> todasPreguntas = preguntasDAO.findAll();

        for (PuestoCompetencia pc : asociaciones) {
            Competencia comp = pc.getCompetencia();
            if (comp == null) continue;

            List<Factor> factoresComp = todosFactores.stream()
                    .filter(f -> !Boolean.TRUE.equals(f.getEliminado())
                            && f.getCompetencia() != null
                            && comp.getId().equals(f.getCompetencia().getId()))
                    .toList();

            boolean compValida = !factoresComp.isEmpty();
            for (Factor f : factoresComp) {
                long cantPreguntas = todasPreguntas.stream()
                        .filter(p -> !Boolean.TRUE.equals(p.getEliminado())
                                && p.getFactor() != null
                                && f.getId().equals(p.getFactor().getId()))
                        .count();
                if (cantPreguntas < 2) {
                    compValida = false;
                    break;
                }
            }

            if (!compValida) {
                invalidas.add(comp.getNombre());
            }
        }

        return invalidas;
    }

    public List<CandidatoClaveDTO> generarClaves(List<CandidatoAEvaluarDTO> candidatos) {
        List<CandidatoClaveDTO> claves = new ArrayList<>();
        List<CandidatoAEvaluarDTO> origen = (candidatos != null && !candidatos.isEmpty())
                ? candidatos
                : this.candidatosSeleccionados;

        for (CandidatoAEvaluarDTO c : origen) {
            if (Boolean.TRUE.equals(c.getHabilitado())) {
                claves.add(new CandidatoClaveDTO(
                        c.getNroCandidato(),
                        c.getApellido(),
                        c.getNombre(),
                        c.getTipoDocumento(),
                        c.getNroDocumento(),
                        generarClaveIngreso()
                ));
            }
        }

        this.candidatosConClaves = claves;
        return claves;
    }

    @Transactional
    public Evaluacion generarEvaluacion(Long idPuesto, List<CandidatoClaveDTO> clavesParam) {
        Long puestoId = (idPuesto != null) ? idPuesto : this.idPuestoSeleccionado;
        List<CandidatoClaveDTO> clavesAProcesar = (clavesParam != null && !clavesParam.isEmpty())
                ? clavesParam
                : this.candidatosConClaves;

        Puesto puesto = (puestoId != null) ? puestoDAO.findById(puestoId).orElse(null) : null;
        Date ahora = new Date();

        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setPuesto(puesto);
        evaluacion.setFechaCreacion(ahora);
        evaluacion = evaluacionDAO.save(evaluacion);
        this.idUltimaEvaluacion = evaluacion.getId();

        if (clavesAProcesar != null) {
            for (CandidatoClaveDTO item : clavesAProcesar) {
                Candidato candidato = (item.getNroCandidato() != null)
                        ? candidatosDAO.findById(item.getNroCandidato()).orElse(null)
                        : null;

                if (candidato != null) {
                    Cuestionario cuestionario = new Cuestionario();
                    cuestionario.setEvaluacion(evaluacion);
                    cuestionario.setCandidato(candidato);
                    cuestionario.setClaveIngreso(item.getClaveIngreso());
                    cuestionario.setFechaCreacion(ahora);
                    cuestionario.setFechaCambioEstado(ahora);
                    cuestionario.setCantidadAccesos(0);
                    cuestionario.setEstado(TipoEstado.ACTIVO);
                    cuestionarioDAO.save(cuestionario);
                }
            }
        }

        return evaluacion;
    }

    public Boolean exportarAExcelConClaves(String ruta, List<CandidatoClaveDTO> claves) {
        if (claves != null && !claves.isEmpty()) {
            this.candidatosConClaves = claves;
        }
        return exportarAExcel(ruta);
    }

    public Boolean exportarAExcel(String ruta) {
        if (ruta == null || ruta.isBlank()) {
            return false;
        }

        String rutaFinal = ruta.trim();
        if (!rutaFinal.toLowerCase().endsWith(".xlsx") && !rutaFinal.toLowerCase().endsWith(".xls")) {
            rutaFinal = rutaFinal + ".xlsx";
        }

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Candidatos_Claves");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Apellido");
            header.createCell(1).setCellValue("Nombre");
            header.createCell(2).setCellValue("Tipo Documento");
            header.createCell(3).setCellValue("Nro Documento");
            header.createCell(4).setCellValue("Clave de Ingreso");

            int rowNum = 1;
            if (this.candidatosConClaves != null) {
                for (CandidatoClaveDTO c : this.candidatosConClaves) {
                    Row row = sheet.createRow(rowNum++);
                    row.createCell(0).setCellValue(c.getApellido() != null ? c.getApellido() : "");
                    row.createCell(1).setCellValue(c.getNombre() != null ? c.getNombre() : "");
                    row.createCell(2).setCellValue(c.getTipoDocumento() != null ? c.getTipoDocumento() : "");
                    row.createCell(3).setCellValue(c.getNroDocumento() != null ? c.getNroDocumento() : "");
                    row.createCell(4).setCellValue(c.getClaveIngreso() != null ? c.getClaveIngreso() : "");
                }
            }

            for (int i = 0; i < 5; i++) {
                sheet.autoSizeColumn(i);
            }

            Path path = Paths.get(rutaFinal);
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }

            try (FileOutputStream fileOut = new FileOutputStream(path.toFile())) {
                workbook.write(fileOut);
            }

            if (this.idUltimaEvaluacion != null) {
                evaluacionDAO.findById(this.idUltimaEvaluacion).ifPresent(ev -> {
                    ev.setNombreArchivoExcel(path.getFileName().toString());
                    evaluacionDAO.save(ev);
                });
            }

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private String generarClaveIngreso() {
        StringBuilder sb = new StringBuilder(8);
        for (int i = 0; i < 8; i++) {
            int idx = random.nextInt(CARACTERES_CLAVE.length());
            sb.append(CARACTERES_CLAVE.charAt(idx));
        }
        return sb.toString();
    }

    // 1. Buscar puestos en la BD y calcular candidatos y evaluaciones completas
    @Transactional(readOnly = true)
    public List<PuestoDTO> buscarPuestosParaOrdenMerito(String codigo, String nombre, String empresa) {
        String codFiltro = (codigo != null && !codigo.isBlank()) ? codigo.trim() : null;
        String nomFiltro = (nombre != null && !nombre.isBlank()) ? nombre.trim() : null;
        String empFiltro = (empresa != null && !empresa.isBlank()) ? empresa.trim() : null;

        List<Puesto> puestos = puestoDAO.buscarPorCriterio(codFiltro, nomFiltro, empFiltro);
        List<PuestoDTO> resultado = new ArrayList<>();

        for (Puesto p : puestos) {
            List<Evaluacion> evaluaciones = evaluacionDAO.findByPuestoId(p.getId());

            int totalCandidatos = 0;
            int evalCompletas = 0;

            for (Evaluacion ev : evaluaciones) {
                List<Cuestionario> cuest = ev.getCuestionarios();
                if (cuest != null && !cuest.isEmpty()) {
                    totalCandidatos += cuest.size();
                    boolean todosCompletos = cuest.stream()
                            .allMatch(c -> c.getEstado() == TipoEstado.COMPLETO);
                    if (todosCompletos) {
                        evalCompletas++;
                    }
                }
            }

            PuestoDTO dto = new PuestoDTO();
            dto.setId(p.getId());
            dto.setCodigo(p.getCodigo());
            dto.setNombrePuesto(p.getNombrePuesto());
            dto.setEmpresa(p.getEmpresa() != null ? p.getEmpresa().getRazonSocial() : "");
            dto.setCantidadCandidatos(totalCandidatos);
            dto.setEvaluacionesCompletas(evalCompletas);
            resultado.add(dto);
        }

        return resultado;
    }

    // 2. Obtener las evaluaciones completas de un puesto para la pantalla de selección
    @Transactional(readOnly = true)
    public List<Evaluacion> obtenerEvaluacionesCompletasPorPuesto(Long idPuesto) {
        return evaluacionDAO.findByPuestoId(idPuesto).stream()
                .filter(ev -> ev.getCuestionarios() != null
                        && !ev.getCuestionarios().isEmpty()
                        && ev.getCuestionarios().stream().allMatch(c -> c.getEstado() == TipoEstado.COMPLETO))
                .toList();
    }

    // 3. Emitir Orden de Mérito real agrupando por ponderaciones mínimas y estado
    @Transactional(readOnly = true)
    public Map<String, List<CandidatoMeritoDTO>> generarOrdenMeritoReal(Long idPuesto, List<Long> idsEvaluaciones) {
        // Ponderación mínima requerida para el puesto (ajustá el criterio según tu regla de negocio)
        double puntajeMinimo = puestoCompetenciaDAO.findAll().stream()
                .filter(pc -> pc.getPuesto() != null && idPuesto.equals(pc.getPuesto().getId()))
                .mapToDouble(pc -> pc.getPonderacionRequerida() != null ? pc.getPonderacionRequerida() : 0.0)
                .average()
                .orElse(6.0);

        List<Cuestionario> cuestionariosSeleccionados = evaluacionDAO.findAllById(idsEvaluaciones).stream()
                .flatMap(ev -> ev.getCuestionarios().stream())
                .toList();

        List<CandidatoMeritoDTO> aprobados = new ArrayList<>();
        List<CandidatoMeritoDTO> noAlcanzaron = new ArrayList<>();
        List<CandidatoMeritoDTO> restoCandidatos = new ArrayList<>();

        for (Cuestionario q : cuestionariosSeleccionados) {
            Candidato cand = q.getCandidato();
            CandidatoMeritoDTO dto = new CandidatoMeritoDTO();
            if (cand != null) {
                dto.setApellido(cand.getApellido());
                dto.setNombre(cand.getNombre());
                dto.setTipoDocumento(cand.getTipoDocumento());
                dto.setNroDocumento(cand.getNroDocumento());
            }
            dto.setPuntajeObtenido(q.getPuntajeObtenido());
            dto.setEstadoCuestionario(q.getEstado() != null ? q.getEstado().name().replace("_", " ") : "");

            if (q.getEstado() == TipoEstado.COMPLETO) {
                double puntaje = q.getPuntajeObtenido() != null ? q.getPuntajeObtenido() : 0.0;
                if (puntaje >= puntajeMinimo) {
                    aprobados.add(dto);
                } else {
                    noAlcanzaron.add(dto);
                }
            } else {
                restoCandidatos.add(dto);
            }
        }

        // Ordena puntaje dentro de cada grupo
        Comparator<CandidatoMeritoDTO> porPuntajeDesc = Comparator.comparing(
                CandidatoMeritoDTO::getPuntajeObtenido,
                Comparator.nullsLast(Comparator.reverseOrder())
        );
        aprobados.sort(porPuntajeDesc);
        noAlcanzaron.sort(porPuntajeDesc);
        restoCandidatos.sort(Comparator.comparing(CandidatoMeritoDTO::getEstadoCuestionario));

        Map<String, List<CandidatoMeritoDTO>> grupos = new LinkedHashMap<>();
        grupos.put("aprobados", aprobados);
        grupos.put("noAlcanzaron", noAlcanzaron);
        grupos.put("restoCandidatos", restoCandidatos);
        return grupos;
    }


}
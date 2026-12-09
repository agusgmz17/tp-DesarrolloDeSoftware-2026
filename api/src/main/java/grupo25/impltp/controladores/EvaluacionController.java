package grupo25.impltp.controladores;

import grupo25.impltp.dao.CandidatosDAO;
import grupo25.impltp.dao.PuestoDAO;
import grupo25.impltp.dto.*;
import grupo25.impltp.entidades.Candidato;
import grupo25.impltp.entidades.Puesto;
import grupo25.impltp.gestores.GestorEvaluacion;
import jakarta.servlet.http.HttpSession;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/evaluaciones/cu025")
public class EvaluacionController {

    private static final String SESSION_RESULTADOS = "cu025_resultados";
    private static final String SESSION_A_EVALUAR = "cu025_a_evaluar";
    private static final String SESSION_HABILITADOS = "cu025_habilitados";
    private static final String SESSION_CLAVES = "cu025_claves";
    private static final String SESSION_ID_PUESTO = "cu025_id_puesto";
    private static final String SESSION_NOMBRE_FUNCION = "cu025_nombre_funcion";

    private final GestorEvaluacion gestorEvaluacion;
    private final CandidatosDAO candidatosDAO;
    private final PuestoDAO puestoDAO;

    public EvaluacionController(
            GestorEvaluacion gestorEvaluacion,
            CandidatosDAO candidatosDAO,
            PuestoDAO puestoDAO
    ) {
        this.gestorEvaluacion = gestorEvaluacion;
        this.candidatosDAO = candidatosDAO;
        this.puestoDAO = puestoDAO;
    }

    @GetMapping
    public String mostrarBusqueda(HttpSession session, Model model) {
        cargarModeloBusqueda(session, model, null, null, null, null, null);
        return "evaluacion/buscar-candidatos";
    }

    @PostMapping("/buscar")
    public String buscarCandidatos(
            @RequestParam(required = false) String apellido,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String nroCandidato,
            HttpSession session,
            Model model
    ) {
        String ape = apellido != null ? apellido.trim() : "";
        String nom = nombre != null ? nombre.trim() : "";
        String nro = nroCandidato != null ? nroCandidato.trim() : "";

        List<Candidato> encontrados = candidatosDAO.buscarPorFiltros(ape, nom, nro);
        List<CandidatoDTO> resultados = new ArrayList<>();

        for (Candidato c : encontrados) {
            CandidatoDTO dto = new CandidatoDTO();
            dto.setNroCandidato(c.getNroCandidato());
            dto.setApellido(c.getApellido());
            dto.setNombre(c.getNombre());
            dto.setTipoDocumento(c.getTipoDocumento());
            dto.setNroDocumento(c.getNroDocumento());
            dto.setFechaNacimiento(c.getFechaNacimiento());
            dto.setGenero(c.getGenero());
            dto.setNacionalidad(c.getNacionalidad());
            dto.setEmail(c.getEmail());
            resultados.add(dto);
        }

        session.setAttribute(SESSION_RESULTADOS, resultados);
        cargarModeloBusqueda(session, model, apellido, nombre, nroCandidato, null, null);
        return "evaluacion/buscar-candidatos";
    }

    @PostMapping("/agregar")
    public String agregarCandidatos(
            @RequestParam(name = "seleccionadosBusqueda", required = false) List<String> nros,
            @RequestParam(required = false) String apellido,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String nroCandidato,
            HttpSession session,
            Model model
    ) {
        if (nros == null || nros.isEmpty()) {
            cargarModeloBusqueda(session, model, apellido, nombre, nroCandidato,
                    "Se debe seleccionar UNO o MÁS candidatos", null);
            return "evaluacion/buscar-candidatos";
        }

        List<CandidatoDTO> resultados = getListaSession(session, SESSION_RESULTADOS);
        List<CandidatoDTO> aEvaluar = getListaSession(session, SESSION_A_EVALUAR);

        for (CandidatoDTO c : resultados) {
            boolean yaAgregado = aEvaluar.stream()
                    .anyMatch(item -> item.getNroCandidato() != null
                            && item.getNroCandidato().equals(c.getNroCandidato()));
            if (nros.contains(c.getNroCandidato()) && !yaAgregado) {
                aEvaluar.add(c);
            }
        }

        resultados.removeIf(c -> nros.contains(c.getNroCandidato()));

        session.setAttribute(SESSION_RESULTADOS, resultados);
        session.setAttribute(SESSION_A_EVALUAR, aEvaluar);
        cargarModeloBusqueda(session, model, apellido, nombre, nroCandidato, null, null);
        return "evaluacion/buscar-candidatos";
    }

    @PostMapping("/quitar")
    public String quitarCandidatos(
            @RequestParam(name = "seleccionadosEvaluar", required = false) List<String> nros,
            @RequestParam(required = false) String apellido,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String nroCandidato,
            HttpSession session,
            Model model
    ) {
        if (nros != null && !nros.isEmpty()) {
            List<CandidatoDTO> resultados = getListaSession(session, SESSION_RESULTADOS);
            List<CandidatoDTO> aEvaluar = getListaSession(session, SESSION_A_EVALUAR);

            List<CandidatoDTO> aQuitar = aEvaluar.stream()
                    .filter(c -> nros.contains(c.getNroCandidato()))
                    .toList();

            for (CandidatoDTO c : aQuitar) {
                boolean yaEstaEnResultados = resultados.stream()
                        .anyMatch(r -> r.getNroCandidato() != null
                                && r.getNroCandidato().equals(c.getNroCandidato()));
                if (!yaEstaEnResultados) {
                    resultados.add(c);
                }
            }

            aEvaluar.removeIf(c -> nros.contains(c.getNroCandidato()));

            session.setAttribute(SESSION_RESULTADOS, resultados);
            session.setAttribute(SESSION_A_EVALUAR, aEvaluar);
        }
        cargarModeloBusqueda(session, model, apellido, nombre, nroCandidato, null, null);
        return "evaluacion/buscar-candidatos";
    }

    @PostMapping("/siguiente-candidatos")
    public String siguienteCandidatos(
            @RequestParam(required = false) String apellido,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String nroCandidato,
            HttpSession session,
            Model model
    ) {
        List<CandidatoDTO> aEvaluar = getListaSession(session, SESSION_A_EVALUAR);
        if (aEvaluar.isEmpty()) {
            cargarModeloBusqueda(session, model, apellido, nombre, nroCandidato,
                    "Se debe seleccionar UNO o MÁS candidatos", null);
            return "evaluacion/buscar-candidatos";
        }

        List<CandidatoAEvaluarDTO> evaluados = gestorEvaluacion.validarCuestionariosActivos(aEvaluar);
        List<CandidatoAEvaluarDTO> inhabilitados = evaluados.stream()
                .filter(c -> Boolean.FALSE.equals(c.getHabilitado()))
                .toList();

        if (!inhabilitados.isEmpty()) {
            cargarModeloBusqueda(session, model, apellido, nombre, nroCandidato, null, inhabilitados);
            return "evaluacion/buscar-candidatos";
        }

        session.setAttribute(SESSION_HABILITADOS, evaluados);
        cargarModeloPuesto(session, model, null, null, null);
        return "evaluacion/seleccionar-puesto";
    }

    @PostMapping("/seleccionar-puesto")
    public String seleccionarPuesto(
            @RequestParam(name = "idPuesto", required = false) Long idPuesto,
            HttpSession session,
            Model model
    ) {
        if (idPuesto == null) {
            cargarModeloPuesto(session, model, null, "Se debe seleccionar una función o puesto", null);
            return "evaluacion/seleccionar-puesto";
        }

        session.setAttribute(SESSION_ID_PUESTO, idPuesto);
        puestoDAO.findById(idPuesto).ifPresent(p ->
                session.setAttribute(SESSION_NOMBRE_FUNCION, sanitizarNombreArchivo(p.getNombrePuesto()))
        );

        List<String> invalidas = gestorEvaluacion.validarCondicionesCompetencias(idPuesto);
        if (!invalidas.isEmpty()) {
            cargarModeloPuesto(session, model, null, null, invalidas);
            return "evaluacion/seleccionar-puesto";
        }

        List<PuestoCompetenciaDTO> competencias = gestorEvaluacion.seleccionarPuesto(idPuesto);
        cargarModeloPuesto(session, model, competencias, null, null);
        return "evaluacion/seleccionar-puesto";
    }

    @PostMapping("/siguiente-puesto")
    public String siguientePuesto(
            @RequestParam(name = "idPuesto", required = false) Long idPuesto,
            HttpSession session,
            Model model
    ) {
        Long idActual = (Long) session.getAttribute(SESSION_ID_PUESTO);
        Long puestoAValidar = (idPuesto != null) ? idPuesto : idActual;

        if (puestoAValidar == null) {
            cargarModeloPuesto(session, model, null, "Se debe seleccionar una función o puesto", null);
            return "evaluacion/seleccionar-puesto";
        }

        session.setAttribute(SESSION_ID_PUESTO, puestoAValidar);
        puestoDAO.findById(puestoAValidar).ifPresent(p ->
                session.setAttribute(SESSION_NOMBRE_FUNCION, sanitizarNombreArchivo(p.getNombrePuesto()))
        );

        List<String> invalidas = gestorEvaluacion.validarCondicionesCompetencias(puestoAValidar);
        if (!invalidas.isEmpty()) {
            cargarModeloPuesto(session, model, null, null, invalidas);
            return "evaluacion/seleccionar-puesto";
        }

        List<PuestoCompetenciaDTO> competencias = gestorEvaluacion.seleccionarPuesto(puestoAValidar);
        List<CandidatoAEvaluarDTO> habilitados = getListaSession(session, SESSION_HABILITADOS);
        List<CandidatoClaveDTO> claves = gestorEvaluacion.generarClaves(habilitados);
        session.setAttribute(SESSION_CLAVES, claves);

        model.addAttribute("candidatosConClaves", claves);
        model.addAttribute("competencias", competencias);
        model.addAttribute("mostrarModalGuardar", false);
        model.addAttribute("mostrarModalExportar", false);
        model.addAttribute("mostrarModalFinalizado", false);
        return "evaluacion/claves-evaluacion";
    }

    @PostMapping("/finalizar")
    public String finalizar(HttpSession session, Model model) {
        Long idPuesto = (Long) session.getAttribute(SESSION_ID_PUESTO);
        List<CandidatoClaveDTO> claves = getListaSession(session, SESSION_CLAVES);

        gestorEvaluacion.generarEvaluacion(idPuesto, claves);

        model.addAttribute("candidatosConClaves", claves);
        model.addAttribute("mostrarModalGuardar", true);
        model.addAttribute("mostrarModalExportar", false);
        model.addAttribute("mostrarModalFinalizado", false);
        return "evaluacion/claves-evaluacion";
    }

    @PostMapping("/exportar/abrir")
    public String abrirExportar(HttpSession session, Model model) {
        String nombreFuncion = (String) session.getAttribute(SESSION_NOMBRE_FUNCION);
        if (nombreFuncion == null || nombreFuncion.isBlank()) {
            nombreFuncion = "NombreFuncion";
        }
        String nombreSugerido = LocalDate.now() + "-" + nombreFuncion + ".xlsx";
        List<CandidatoClaveDTO> claves = getListaSession(session, SESSION_CLAVES);

        model.addAttribute("candidatosConClaves", claves);
        model.addAttribute("mostrarModalGuardar", false);
        model.addAttribute("mostrarModalExportar", true);
        model.addAttribute("mostrarModalFinalizado", false);
        model.addAttribute("nombreArchivoSugerido", nombreSugerido);
        return "evaluacion/claves-evaluacion";
    }

    @GetMapping("/exportar/cancelar")
    public String cancelarExportacion(HttpSession session, Model model) {
        List<CandidatoClaveDTO> claves = getListaSession(session, SESSION_CLAVES);
        model.addAttribute("candidatosConClaves", claves);
        model.addAttribute("mostrarModalGuardar", true);
        model.addAttribute("mostrarModalExportar", false);
        model.addAttribute("mostrarModalFinalizado", false);
        return "evaluacion/claves-evaluacion";
    }

    @PostMapping("/exportar/guardar")
    public ResponseEntity<byte[]> guardarExportacion(
            @RequestParam(required = false) String nombreArchivo,
            HttpSession session
    ) {
        String nombreFuncion = (String) session.getAttribute(SESSION_NOMBRE_FUNCION);
        if (nombreFuncion == null || nombreFuncion.isBlank()) {
            nombreFuncion = "NombreFuncion";
        }

        String archivoLimpio = (nombreArchivo != null && !nombreArchivo.isBlank())
                ? nombreArchivo.trim()
                : (LocalDate.now() + "-" + nombreFuncion + ".xlsx");

        if (!archivoLimpio.toLowerCase().endsWith(".xlsx") && !archivoLimpio.toLowerCase().endsWith(".xls")) {
            archivoLimpio = archivoLimpio + ".xlsx";
        }

        List<CandidatoClaveDTO> claves = getListaSession(session, SESSION_CLAVES);
        gestorEvaluacion.exportarAExcelConClaves(archivoLimpio, claves);

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Candidatos_Claves");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Apellido");
            header.createCell(1).setCellValue("Nombre");
            header.createCell(2).setCellValue("Tipo Documento");
            header.createCell(3).setCellValue("Nro Documento");
            header.createCell(4).setCellValue("Clave de Ingreso");

            int rowNum = 1;
            if (claves != null) {
                for (CandidatoClaveDTO c : claves) {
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

            workbook.write(out);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + archivoLimpio + "\"")
                    .contentType(MediaType.parseMediaType(
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(out.toByteArray());

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/cancelar")
    public String cancelar(HttpSession session) {
        limpiarEstado(session);
        return "redirect:/menu";
    }

    private void cargarModeloBusqueda(
            HttpSession session,
            Model model,
            String apellido,
            String nombre,
            String nroCandidato,
            String error,
            List<CandidatoAEvaluarDTO> inhabilitados
    ) {
        model.addAttribute("filtroApellido", apellido);
        model.addAttribute("filtroNombre", nombre);
        model.addAttribute("filtroNro", nroCandidato);
        model.addAttribute("resultadosBusqueda", getListaSession(session, SESSION_RESULTADOS));
        model.addAttribute("candidatosAEvaluar", getListaSession(session, SESSION_A_EVALUAR));
        model.addAttribute("error", error);
        model.addAttribute("inhabilitados", inhabilitados);
    }

    private void cargarModeloPuesto(
            HttpSession session,
            Model model,
            List<PuestoCompetenciaDTO> competencias,
            String error,
            List<String> competenciasInvalidas
    ) {
        List<PuestoDTO> puestosDisponibles = new ArrayList<>();
        for (Puesto p : puestoDAO.findAll()) {
            if (Boolean.TRUE.equals(p.getEliminado())) continue;
            PuestoDTO dto = new PuestoDTO();
            dto.setId(p.getId());
            dto.setCodigo(p.getCodigo());
            dto.setNombrePuesto(p.getNombrePuesto());
            dto.setDescripcion(p.getDescripcion());
            if (p.getEmpresa() != null) {
                dto.setEmpresa(p.getEmpresa().getRazonSocial());
            }
            puestosDisponibles.add(dto);
        }

        model.addAttribute("puestosDisponibles", puestosDisponibles);
        model.addAttribute("idPuestoSeleccionado", session.getAttribute(SESSION_ID_PUESTO));
        model.addAttribute("competencias", competencias);
        model.addAttribute("error", error);
        model.addAttribute("competenciasInvalidas", competenciasInvalidas);
    }

    private void limpiarEstado(HttpSession session) {
        session.removeAttribute(SESSION_RESULTADOS);
        session.removeAttribute(SESSION_A_EVALUAR);
        session.removeAttribute(SESSION_HABILITADOS);
        session.removeAttribute(SESSION_CLAVES);
        session.removeAttribute(SESSION_ID_PUESTO);
        session.removeAttribute(SESSION_NOMBRE_FUNCION);
    }

    @SuppressWarnings("unchecked")
    private <T> List<T> getListaSession(HttpSession session, String key) {
        Object val = session.getAttribute(key);
        if (val instanceof List<?> list) {
            return (List<T>) list;
        }
        List<T> nueva = new ArrayList<>();
        session.setAttribute(key, nueva);
        return nueva;
    }

    private String sanitizarNombreArchivo(String texto) {
        if (texto == null || texto.isBlank()) return "NombreFuncion";
        return texto.trim().replaceAll("[^a-zA-Z0-9_-]", "_");
    }
}
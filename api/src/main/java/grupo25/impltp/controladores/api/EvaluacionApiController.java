package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.ArchivoExcelDTO;
import grupo25.impltp.dto.CandidatoClaveDTO;
import grupo25.impltp.dto.CandidatoDTO;
import grupo25.impltp.dto.ConfirmarEvaluacionDTO;
import grupo25.impltp.dto.EvaluacionGeneradaDTO;
import grupo25.impltp.dto.PuestoCompetenciaDTO;
import grupo25.impltp.dto.PuestoDTO;
import grupo25.impltp.dto.SolicitudEvaluacionDTO;
import grupo25.impltp.gestores.GestorEvaluacion;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * CU025 – Evaluar candidatos. Solo consultores. La búsqueda de candidatos (paso 3) es
 * {@code GET /api/candidatos}; el carrito "Candidatos a evaluar" lo mantiene el front.
 */
@RestController
@RequestMapping("/api/evaluaciones")
public class EvaluacionApiController {

    private static final MediaType EXCEL = MediaType.parseMediaType("application/vnd.ms-excel");

    private final GestorEvaluacion gestor;

    public EvaluacionApiController(GestorEvaluacion gestor) {
        this.gestor = gestor;
    }

    /** Pasos 4.A y 6: 400 si no hay candidatos, 409 si alguno tiene cuestionario activo o en proceso. */
    @PostMapping("/validar-candidatos")
    public List<CandidatoDTO> validarCandidatos(@RequestBody SolicitudEvaluacionDTO solicitud) {
        return gestor.validarCandidatos(solicitud.nrosCandidato());
    }

    /** Paso 8: puestos con su empresa. */
    @GetMapping("/puestos")
    public List<PuestoDTO> puestos() {
        return gestor.listarPuestos();
    }

    /** Pasos 9 y 9.A: competencias del puesto con su ponderación; 409 si alguna no es evaluable. */
    @GetMapping("/puestos/{idPuesto}/competencias")
    public List<PuestoCompetenciaDTO> competencias(@PathVariable Long idPuesto) {
        return gestor.consultarCompetencias(idPuesto);
    }

    /** Paso 11: claves de ingreso generadas (no se guarda nada todavía). */
    @PostMapping("/claves")
    public List<CandidatoClaveDTO> claves(@RequestBody SolicitudEvaluacionDTO solicitud) {
        return gestor.generarClaves(solicitud.idPuesto(), solicitud.nrosCandidato());
    }

    /** Pasos 12-13: guarda la evaluación y sus cuestionarios ACTIVOS. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EvaluacionGeneradaDTO finalizar(@RequestBody ConfirmarEvaluacionDTO confirmacion) {
        return gestor.generarEvaluacion(confirmacion.idPuesto(), confirmacion.candidatos());
    }

    /** Pasos 14-17: descarga la planilla {@code aaaa-mm-dd-hh-mm-NombreFunción.xls}. */
    @PostMapping("/{idEvaluacion}/exportar")
    public ResponseEntity<byte[]> exportar(@PathVariable Long idEvaluacion) {
        ArchivoExcelDTO archivo = gestor.exportarExcel(idEvaluacion);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(archivo.nombre(), StandardCharsets.UTF_8).build().toString())
                .contentType(EXCEL)
                .body(archivo.contenido());
    }
}

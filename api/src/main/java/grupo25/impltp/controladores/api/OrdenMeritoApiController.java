package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.EvaluacionResumenDTO;
import grupo25.impltp.dto.PuestoDTO;
import grupo25.impltp.dto.ReporteOrdenMeritoDTO;
import grupo25.impltp.dto.SolicitudOrdenMeritoDTO;
import grupo25.impltp.gestores.GestorOrdenMerito;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** CU028 – Emitir orden de mérito. Solo consultores (perfil por defecto de la API). */
@RestController
@RequestMapping("/api/orden-merito")
public class OrdenMeritoApiController {

    private final GestorOrdenMerito gestor;

    public OrdenMeritoApiController(GestorOrdenMerito gestor) {
        this.gestor = gestor;
    }

    /** Pasos 3-4: puestos que coinciden con los criterios. Al menos uno es obligatorio (400). */
    @GetMapping("/puestos")
    public List<PuestoDTO> buscarPuestos(@RequestParam(required = false) String codigo,
                                         @RequestParam(required = false) String puesto,
                                         @RequestParam(required = false) String empresa) {
        return gestor.buscarPuestos(codigo, puesto, empresa);
    }

    /** Paso 6: evaluaciones del puesto. 409 si no tiene ninguna (FA 6.A). */
    @GetMapping("/puestos/{idPuesto}/evaluaciones")
    public List<EvaluacionResumenDTO> evaluaciones(@PathVariable Long idPuesto) {
        return gestor.listarEvaluaciones(idPuesto);
    }

    /** Paso 7: emite el orden de mérito. Sin cuerpo o con lista vacía = TODAS las evaluaciones. */
    @PostMapping("/puestos/{idPuesto}")
    public ReporteOrdenMeritoDTO emitir(@PathVariable Long idPuesto,
                                        @RequestBody(required = false) SolicitudOrdenMeritoDTO solicitud) {
        return gestor.emitir(idPuesto, solicitud != null ? solicitud.idsEvaluaciones() : null);
    }
}

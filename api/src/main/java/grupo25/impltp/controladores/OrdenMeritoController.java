package grupo25.impltp.controladores;

import grupo25.impltp.dao.PuestoDAO;
import grupo25.impltp.dto.CandidatoMeritoDTO;
import grupo25.impltp.dto.PuestoDTO;
import grupo25.impltp.entidades.Evaluacion;
import grupo25.impltp.entidades.Puesto;
import grupo25.impltp.gestores.GestorEvaluacion;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.PostMapping;
@Controller
@RequestMapping("/orden-merito")
public class OrdenMeritoController {
    private final GestorEvaluacion gestorEvaluacion;
    private final PuestoDAO puestoDAO;

    public OrdenMeritoController(GestorEvaluacion gestorEvaluacion, PuestoDAO puestoDAO) {
        this.gestorEvaluacion = gestorEvaluacion;
        this.puestoDAO = puestoDAO;
    }

    @GetMapping
    public String mostrarPantallaOrdenMerito(Model model) {
        model.addAttribute("busquedaRealizada", false);
        return "orden-merito";
    }

    @GetMapping("/buscar")
    public String buscarPuestos(
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String puesto,
            @RequestParam(required = false) String empresa,
            Model model) {

        List<PuestoDTO> resultados = gestorEvaluacion.buscarPuestosParaOrdenMerito(codigo, puesto, empresa);

        model.addAttribute("codigoBuscado", codigo);
        model.addAttribute("puestoBuscado", puesto);
        model.addAttribute("empresaBuscada", empresa);
        model.addAttribute("resultados", resultados);
        model.addAttribute("busquedaRealizada", true);

        return "orden-merito";
    }

    @GetMapping("/emitir/{idPuesto}")
    public String seleccionarEvaluaciones(
            @PathVariable Long idPuesto,
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String puesto,
            @RequestParam(required = false) String empresa,
            Model model) {

        List<Evaluacion> evaluacionesCompletas = gestorEvaluacion.obtenerEvaluacionesCompletasPorPuesto(idPuesto);

        if (evaluacionesCompletas.isEmpty()) {
            List<PuestoDTO> resultados = gestorEvaluacion.buscarPuestosParaOrdenMerito(codigo, puesto, empresa);
            model.addAttribute("codigoBuscado", codigo);
            model.addAttribute("puestoBuscado", puesto);
            model.addAttribute("empresaBuscada", empresa);
            model.addAttribute("resultados", resultados);
            model.addAttribute("busquedaRealizada", true);
            model.addAttribute("errorEmision", "El puesto seleccionado no posee evaluaciones completas");
            return "orden-merito";
        }

        Puesto puestoEntidad = puestoDAO.findById(idPuesto).orElseThrow();
        PuestoDTO puestoDTO = new PuestoDTO();
        puestoDTO.setId(puestoEntidad.getId());
        puestoDTO.setCodigo(puestoEntidad.getCodigo());
        puestoDTO.setNombrePuesto(puestoEntidad.getNombrePuesto());

        model.addAttribute("puestoSeleccionado", puestoDTO);
        model.addAttribute("evaluaciones", evaluacionesCompletas);
        return "seleccion-evaluacion";
    }

    @PostMapping("/generar")
    public String generarOrdenMerito(
            @RequestParam Long idPuesto,
            @RequestParam(name = "evaluacionesSeleccionadas", required = false) List<Long> evaluacionesSeleccionadas,
            Model model) {

        Puesto puestoEntidad = puestoDAO.findById(idPuesto).orElseThrow();
        PuestoDTO puestoDTO = new PuestoDTO();
        puestoDTO.setId(puestoEntidad.getId());
        puestoDTO.setCodigo(puestoEntidad.getCodigo());
        puestoDTO.setNombrePuesto(puestoEntidad.getNombrePuesto());
        puestoDTO.setEmpresa(puestoEntidad.getEmpresa() != null ? puestoEntidad.getEmpresa().getRazonSocial() : "");

        Map<String, List<CandidatoMeritoDTO>> grupos =
                gestorEvaluacion.generarOrdenMeritoReal(idPuesto, evaluacionesSeleccionadas);

        String evalTexto = evaluacionesSeleccionadas.stream()
                .map(id -> "E" + String.format("%03d", id))
                .collect(Collectors.joining(", "));

        model.addAttribute("puesto", puestoDTO);
        model.addAttribute("evaluacionTexto", evalTexto);
        model.addAttribute("aprobados", grupos.get("aprobados"));
        model.addAttribute("noAlcanzaron", grupos.get("noAlcanzaron"));
        model.addAttribute("restoCandidatos", grupos.get("restoCandidatos"));

        return "emitir-orden-detalle";
    }
}
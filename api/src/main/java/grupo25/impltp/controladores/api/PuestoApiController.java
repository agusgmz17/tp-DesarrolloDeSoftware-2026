package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.PuestoDTO;
import grupo25.impltp.gestores.GestorDePuestos;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * CU009 – Dar de alta puesto o función (y listado de puestos activos).
 * Solo para consultores (perfil por defecto de la API).
 */
@RestController
@RequestMapping("/api/puestos")
public class PuestoApiController {

    private final GestorDePuestos gestorDePuestos;

    public PuestoApiController(GestorDePuestos gestorDePuestos) {
        this.gestorDePuestos = gestorDePuestos;
    }

    /**
     * Lista todos los puestos activos del sistema.
     */
    @GetMapping
    public List<PuestoDTO> listar() {
        return gestorDePuestos.listarPuestos();
    }

    /**
     * CU009: registra un nuevo puesto o función con sus competencias y ponderaciones.
     *
     * @param dto datos del puesto a crear
     * @return puesto creado (HTTP 201)
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PuestoDTO crear(@RequestBody PuestoDTO dto) {
        return gestorDePuestos.darAltaPuesto(dto);
    }
}
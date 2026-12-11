package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.PuestoDTO;
import grupo25.impltp.gestores.GestorDePuestos;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/puestos")
public class PuestoApiController {

    private final GestorDePuestos gestorDePuestos;

    public PuestoApiController(GestorDePuestos gestorDePuestos) {
        this.gestorDePuestos = gestorDePuestos;
    }

    @PostMapping
    public ResponseEntity darAltaPuesto(@RequestBody PuestoDTO dto) {
        gestorDePuestos.darAltaPuesto(dto);
        String nombre = dto.getNombrePuesto() != null ? dto.getNombrePuesto().trim().toUpperCase() : "";
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                        "mensaje", "El puesto " + nombre + " se ha creado correctamente ¿Desea cargar otro?"
                ));
    }
}
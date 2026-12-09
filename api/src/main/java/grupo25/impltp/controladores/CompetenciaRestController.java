package grupo25.impltp.controladores;

import grupo25.impltp.dto.CompetenciaDTO;
import grupo25.impltp.excepciones.ValidacionException;
import grupo25.impltp.gestores.GestorCompetencias;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/competencias")
@CrossOrigin(origins = "http://localhost:3000")
public class CompetenciaRestController {

    private final GestorCompetencias gestorCompetencias;

    public CompetenciaRestController(GestorCompetencias gestorCompetencias) {
        this.gestorCompetencias = gestorCompetencias;
    }

    @GetMapping
    public ResponseEntity<List<CompetenciaDTO>> listar() {
        return ResponseEntity.ok(gestorCompetencias.listarCompetencias());
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody CompetenciaDTO dto) {
        try {
            CompetenciaDTO creada = gestorCompetencias.darAltaCompetencia(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(creada);
        } catch (ValidacionException ex) {
            return ResponseEntity.badRequest().body(Map.of("errores", ex.getErrores()));
        }
    }
}
package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.CompetenciaDTO;
import grupo25.impltp.gestores.GestorCompetencias;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * CU013 – Dar de alta competencia (y listado de competencias activas).
 * Solo para consultores (perfil por defecto de la API).
 */
@RestController
@RequestMapping("/api/competencias")
public class CompetenciaApiController {

    private final GestorCompetencias gestorCompetencias;

    public CompetenciaApiController(GestorCompetencias gestorCompetencias) {
        this.gestorCompetencias = gestorCompetencias;
    }

    /**
     * Lista todas las competencias activas del sistema.
     */
    @GetMapping
    public List<CompetenciaDTO> listar() {
        return gestorCompetencias.listarCompetencias();
    }

    /**
     * CU013: registra una nueva competencia.
     *
     * @param dto datos de la competencia
     * @return competencia creada (HTTP 201)
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompetenciaDTO crear(@RequestBody CompetenciaDTO dto) {
        return gestorCompetencias.darAltaCompetencia(dto);
    }
}
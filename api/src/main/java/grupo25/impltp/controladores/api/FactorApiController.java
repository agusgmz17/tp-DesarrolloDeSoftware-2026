package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.FactorDTO;
import grupo25.impltp.gestores.GestorFactores;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * CU017 – Dar de alta factor (y listado de factores activos).
 * Solo para consultores (perfil por defecto de la API).
 */
@RestController
@RequestMapping("/api/factores")
public class FactorApiController {

    private final GestorFactores gestorFactores;

    public FactorApiController(GestorFactores gestorFactores) {
        this.gestorFactores = gestorFactores;
    }

    /**
     * Lista los factores activos; si se informa {@code idCompetencia}, filtra por esa competencia.
     */
    @GetMapping
    public List<FactorDTO> listar(@RequestParam(required = false) Long idCompetencia) {
        return gestorFactores.listarFactores(idCompetencia);
    }

    /**
     * CU017: registra un nuevo factor asociado a una competencia.
     *
     * @param dto datos del factor
     * @return factor creado (HTTP 201)
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FactorDTO crear(@RequestBody FactorDTO dto) {
        return gestorFactores.darAltaFactor(dto);
    }
}
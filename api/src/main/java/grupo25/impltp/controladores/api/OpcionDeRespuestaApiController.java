package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.OpcionDeRespuestaDTO;
import grupo25.impltp.gestores.GestorOpcionesRespuesta;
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
 * CU024 – Gestionar opciones de respuesta (búsqueda/listado) y CU029 – Dar de alta opción de respuesta.
 * Solo para consultores (perfil por defecto de la API).
 */
@RestController
@RequestMapping("/api/opciones-respuesta")
public class OpcionDeRespuestaApiController {

    private final GestorOpcionesRespuesta gestorOpcionesRespuesta;

    public OpcionDeRespuestaApiController(GestorOpcionesRespuesta gestorOpcionesRespuesta) {
        this.gestorOpcionesRespuesta = gestorOpcionesRespuesta;
    }

    /**
     * CU024: busca opciones de respuesta activas, opcionalmente filtrando por nombre.
     */
    @GetMapping
    public List<OpcionDeRespuestaDTO> buscar(@RequestParam(required = false) String nombre) {
        return gestorOpcionesRespuesta.buscarOpciones(nombre);
    }

    /**
     * CU029: registra una nueva opción de respuesta.
     *
     * @param dto datos de la opción de respuesta
     * @return opción creada (HTTP 201)
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OpcionDeRespuestaDTO crear(@RequestBody OpcionDeRespuestaDTO dto) {
        return gestorOpcionesRespuesta.darAltaOpcion(dto);
    }
}
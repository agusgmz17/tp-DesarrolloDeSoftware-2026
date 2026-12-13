package grupo25.impltp.gestores;

import grupo25.impltp.dao.OpcionDeRespuestaDAO;
import grupo25.impltp.dto.OpcionDeRespuestaDTO;
import grupo25.impltp.entidades.OpcionDeRespuesta;
import grupo25.impltp.excepciones.ValidacionException;
import grupo25.impltp.servicios.OpcionDeRespuestaBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Lógica de negocio para CU024 (Gestionar opciones de respuesta) y CU029 (Dar de alta opción de respuesta).
 */
@Service
public class GestorOpcionesRespuesta {

    private final OpcionDeRespuestaDAO opcionDeRespuestaDAO;

    public GestorOpcionesRespuesta(OpcionDeRespuestaDAO opcionDeRespuestaDAO) {
        this.opcionDeRespuestaDAO = opcionDeRespuestaDAO;
    }

    /**
     * CU024: busca opciones de respuesta activas. Si {@code nombre} es nulo o vacío, devuelve todas las activas;
     * en caso contrario, filtra por criterio "contiene" sin distinguir mayúsculas.
     *
     * @param nombre filtro opcional por nombre
     * @return lista de opciones de respuesta ordenadas alfabéticamente
     */
    @Transactional(readOnly = true)
    public List<OpcionDeRespuestaDTO> buscarOpciones(String nombre) {
        List<OpcionDeRespuesta> opciones = (nombre == null || nombre.isBlank())
                ? opcionDeRespuestaDAO.findByEliminadoFalseOrderByNombreAsc()
                : opcionDeRespuestaDAO.findByEliminadoFalseAndNombreContainingIgnoreCaseOrderByNombreAsc(nombre.trim());

        return opciones.stream().map(this::aDTO).toList();
    }

    /**
     * CU029: valida, construye mediante {@link OpcionDeRespuestaBuilder}, verifica unicidad de nombre
     * y registra la nueva opción de respuesta.
     *
     * @param dto datos de la opción de respuesta a crear
     * @return opción de respuesta creada con su id asignado
     * @throws ValidacionException   (HTTP 400) si faltan campos obligatorios
     * @throws IllegalStateException (HTTP 409) si ya existe una opción activa con el mismo nombre
     */
    @Transactional
    public OpcionDeRespuestaDTO darAltaOpcion(OpcionDeRespuestaDTO dto) {
        OpcionDeRespuesta nueva = new OpcionDeRespuestaBuilder()
                .conNombre(dto != null ? dto.getNombre() : null)
                .conDescripcion(dto != null ? dto.getDescripcion() : null)
                .build();

        if (opcionDeRespuestaDAO.existsByNombreIgnoreCaseAndEliminadoFalse(nueva.getNombre())) {
            throw new IllegalStateException("Ya existe una opción de respuesta con el nombre ingresado.");
        }

        OpcionDeRespuesta guardada = opcionDeRespuestaDAO.save(nueva);
        return aDTO(guardada);
    }

    private OpcionDeRespuestaDTO aDTO(OpcionDeRespuesta o) {
        OpcionDeRespuestaDTO dto = new OpcionDeRespuestaDTO();
        dto.setId(o.getId() != null ? o.getId().longValue() : null);
        dto.setNombre(o.getNombre());
        dto.setDescripcion(o.getDescripcion());
        return dto;
    }
}
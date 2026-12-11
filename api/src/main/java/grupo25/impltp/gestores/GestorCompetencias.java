package grupo25.impltp.gestores;

import grupo25.impltp.dao.CompetenciaDAO;
import grupo25.impltp.dto.CompetenciaDTO;
import grupo25.impltp.entidades.Competencia;
import grupo25.impltp.excepciones.ValidacionException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Lógica de negocio para la gestión de competencias (CU013 – Dar de alta competencia).
 */
@Service
public class GestorCompetencias {

    private final CompetenciaDAO competenciaDAO;

    public GestorCompetencias(CompetenciaDAO competenciaDAO) {
        this.competenciaDAO = competenciaDAO;
    }

    /**
     * Lista todas las competencias activas (no eliminadas).
     *
     * @return lista de competencias activas
     */
    @Transactional(readOnly = true)
    public List<CompetenciaDTO> listarCompetencias() {
        return competenciaDAO.findByEliminadoFalse().stream()
                .map(this::aDTO)
                .toList();
    }

    /**
     * CU013: valida los datos obligatorios, normaliza a mayúsculas, verifica unicidad
     * de código y nombre, y registra la nueva competencia.
     *
     * @param dto datos de la competencia a crear
     * @return competencia creada con su id asignado
     * @throws ValidacionException   (HTTP 400) si faltan campos obligatorios
     * @throws IllegalStateException (HTTP 409) si el código y/o nombre ya existen
     */
    @Transactional
    public CompetenciaDTO darAltaCompetencia(CompetenciaDTO dto) {
        List<String> omisiones = new ArrayList<>();

        String codigo = normalizar(dto != null ? dto.getCodigo() : null);
        String nombre = normalizar(dto != null ? dto.getNombre() : null);
        String descripcion = normalizar(dto != null ? dto.getDescripcion() : null);

        if (codigo.isEmpty()) {
            omisiones.add("Debe ingresar el código de la competencia.");
        }
        if (nombre.isEmpty()) {
            omisiones.add("Debe ingresar el nombre de la competencia.");
        }
        if (descripcion.isEmpty()) {
            omisiones.add("Debe ingresar la descripción de la competencia.");
        }

        if (!omisiones.isEmpty()) {
            throw new ValidacionException("Debe completar todos los campos obligatorios.", omisiones);
        }

        boolean codigoExiste = competenciaDAO.existsByCodigoIgnoreCaseAndEliminadoFalse(codigo);
        boolean nombreExiste = competenciaDAO.existsByNombreIgnoreCaseAndEliminadoFalse(nombre);

        if (codigoExiste && nombreExiste) {
            throw new IllegalStateException("Ya existe una competencia con el código y el nombre ingresados.");
        }
        if (codigoExiste) {
            throw new IllegalStateException("Ya existe una competencia con el código ingresado.");
        }
        if (nombreExiste) {
            throw new IllegalStateException("Ya existe una competencia con el nombre ingresado.");
        }

        Competencia competencia = new Competencia();
        competencia.setCodigo(codigo);
        competencia.setNombre(nombre);
        competencia.setDescripcion(descripcion);
        competencia.setEliminado(false);

        Competencia guardada = competenciaDAO.save(competencia);
        return aDTO(guardada);
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase();
    }

    private CompetenciaDTO aDTO(Competencia c) {
        CompetenciaDTO dto = new CompetenciaDTO();
        dto.setId(c.getId());
        dto.setCodigo(c.getCodigo());
        dto.setNombre(c.getNombre());
        dto.setDescripcion(c.getDescripcion());
        return dto;
    }
}
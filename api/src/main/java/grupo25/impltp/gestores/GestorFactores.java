package grupo25.impltp.gestores;

import grupo25.impltp.dao.CompetenciaDAO;
import grupo25.impltp.dao.FactorDAO;
import grupo25.impltp.dto.FactorDTO;
import grupo25.impltp.entidades.Competencia;
import grupo25.impltp.entidades.Factor;
import grupo25.impltp.excepciones.ValidacionException;
import grupo25.impltp.web.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Lógica de negocio para la gestión de factores (CU017 – Dar de alta factor).
 */
@Service
public class GestorFactores {

    private final FactorDAO factorDAO;
    private final CompetenciaDAO competenciaDAO;

    public GestorFactores(FactorDAO factorDAO, CompetenciaDAO competenciaDAO) {
        this.factorDAO = factorDAO;
        this.competenciaDAO = competenciaDAO;
    }

    /**
     * Lista los factores activos, opcionalmente filtrados por competencia y ordenados por nroOrden.
     *
     * @param idCompetencia id de competencia para filtrar (puede ser {@code null})
     * @return lista de factores activos
     */
    @Transactional(readOnly = true)
    public List<FactorDTO> listarFactores(Long idCompetencia) {
        List<Factor> factores = (idCompetencia != null)
                ? factorDAO.findByCompetenciaIdAndEliminadoFalseOrderByNroOrdenAsc(idCompetencia)
                : factorDAO.findByEliminadoFalse();
        return factores.stream().map(this::aDTO).toList();
    }

    /**
     * CU017: valida los campos obligatorios, normaliza a mayúsculas, verifica la existencia
     * de la competencia y la unicidad de código, nombre y número de orden por competencia.
     *
     * @param dto datos del factor a crear
     * @return factor creado con su id asignado
     * @throws ValidacionException          (HTTP 400) si faltan datos obligatorios o el orden es inválido
     * @throws RecursoNoEncontradoException (HTTP 404) si la competencia no existe o está eliminada
     * @throws IllegalStateException        (HTTP 409) si el código, nombre o número de orden ya existen
     */
    @Transactional
    public FactorDTO darAltaFactor(FactorDTO dto) {
        List<String> omisiones = new ArrayList<>();

        String codigo = normalizar(dto != null ? dto.getCodigo() : null);
        String nombre = normalizar(dto != null ? dto.getNombre() : null);
        String descripcion = normalizar(dto != null ? dto.getDescripcion() : null);
        Long idCompetencia = dto != null ? dto.getIdCompetencia() : null;
        Integer nroOrden = dto != null ? dto.getNroOrden() : null;

        if (idCompetencia == null) {
            omisiones.add("Debe seleccionar una competencia.");
        }
        if (codigo.isEmpty()) {
            omisiones.add("Debe ingresar el código del factor.");
        }
        if (nombre.isEmpty()) {
            omisiones.add("Debe ingresar el nombre del factor.");
        }
        if (descripcion.isEmpty()) {
            omisiones.add("Debe ingresar la descripción del factor.");
        }
        if (nroOrden == null) {
            omisiones.add("Debe ingresar el número de orden.");
        } else if (nroOrden <= 0) {
            omisiones.add("El número de orden debe ser mayor a cero.");
        }

        if (!omisiones.isEmpty()) {
            throw new ValidacionException("Debe completar todos los campos obligatorios.", omisiones);
        }

        Competencia competencia = competenciaDAO.findById(idCompetencia)
                .filter(c -> !Boolean.TRUE.equals(c.getEliminado()))
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La competencia seleccionada no existe o fue eliminada."));

        boolean codigoExiste = factorDAO.existsByCodigoIgnoreCaseAndEliminadoFalse(codigo);
        boolean nombreExiste = factorDAO.existsByNombreIgnoreCaseAndEliminadoFalse(nombre);

        if (codigoExiste && nombreExiste) {
            throw new IllegalStateException("Ya existe un factor con el código y el nombre ingresados.");
        }
        if (codigoExiste) {
            throw new IllegalStateException("Ya existe un factor con el código ingresado.");
        }
        if (nombreExiste) {
            throw new IllegalStateException("Ya existe un factor con el nombre ingresado.");
        }

        if (factorDAO.existsByCompetenciaIdAndNroOrdenAndEliminadoFalse(idCompetencia, nroOrden)) {
            throw new IllegalStateException(
                    "Ya existe un factor con el número de orden " + nroOrden + " para la competencia seleccionada.");
        }

        Factor factor = new Factor();
        factor.setCodigo(codigo);
        factor.setNombre(nombre);
        factor.setDescripcion(descripcion);
        factor.setNroOrden(nroOrden);
        factor.setCompetencia(competencia);
        factor.setEliminado(false);

        Factor guardado = factorDAO.save(factor);
        return aDTO(guardado);
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase();
    }

    private FactorDTO aDTO(Factor f) {
        FactorDTO dto = new FactorDTO();
        dto.setId(f.getId());
        dto.setCodigo(f.getCodigo());
        dto.setNombre(f.getNombre());
        dto.setDescripcion(f.getDescripcion());
        dto.setNroOrden(f.getNroOrden());
        if (f.getCompetencia() != null) {
            dto.setIdCompetencia(f.getCompetencia().getId());
            dto.setNombreCompetencia(f.getCompetencia().getNombre());
        }
        return dto;
    }
}
package grupo25.impltp.gestores;

import grupo25.impltp.dao.CompetenciaDAO;
import grupo25.impltp.dto.CompetenciaDTO;
import grupo25.impltp.entidades.Competencia;
import grupo25.impltp.entidades.TipoCompetencia;
import grupo25.impltp.excepciones.ValidacionException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class GestorCompetencias {

    private final CompetenciaDAO competenciaDAO;

    public GestorCompetencias(CompetenciaDAO competenciaDAO) {
        this.competenciaDAO = competenciaDAO;
    }

    @Transactional(readOnly = true)
    public List<CompetenciaDTO> listarCompetencias() {
        return competenciaDAO.findByEliminadoFalse().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Transactional
    public CompetenciaDTO darAltaCompetencia(CompetenciaDTO dto) {
        List<String> errores = new ArrayList<>();

        // FA 2.A: Validar campos obligatorios (todos juntos)
        if (dto == null) {
            errores.add("Debe ingresar los datos de la competencia.");
            throw new ValidacionException(errores);
        }

        String codigo = (dto.getCodigo() != null) ? dto.getCodigo().trim().toUpperCase() : "";
        String nombre = (dto.getNombre() != null) ? dto.getNombre().trim().toUpperCase() : "";
        String descripcion = (dto.getDescripcion() != null) ? dto.getDescripcion().trim().toUpperCase() : "";

        if (codigo.isEmpty()) {
            errores.add("El campo Código es obligatorio.");
        }
        if (nombre.isEmpty()) {
            errores.add("El campo Nombre es obligatorio.");
        }
        if (descripcion.isEmpty()) {
            errores.add("El campo Descripción es obligatorio.");
        }

        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }

        // FA 2.B: Validar existencia previa de código y/o nombre
        if (competenciaDAO.existsByCodigoIgnoreCaseAndEliminadoFalse(codigo)) {
            errores.add("El código \"" + codigo + "\" ya existe.");
        }
        if (competenciaDAO.existsByNombreIgnoreCaseAndEliminadoFalse(nombre)) {
            errores.add("El nombre \"" + nombre + "\" ya existe.");
        }

        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }

        // Paso 3: Crear y guardar la nueva competencia (siempre en mayúsculas)
        Competencia nueva = new Competencia();
        nueva.setCodigo(codigo);
        nueva.setNombre(nombre);
        nueva.setDescripcion(descripcion);
        nueva.setEliminado(false);

        if (dto.getTipo() != null && !dto.getTipo().isBlank()) {
            nueva.setTipo(TipoCompetencia.valueOf(dto.getTipo().trim().toUpperCase()));
        }

        Competencia guardada = competenciaDAO.save(nueva);
        return convertirADTO(guardada);
    }

    private CompetenciaDTO convertirADTO(Competencia c) {
        CompetenciaDTO dto = new CompetenciaDTO();
        dto.setId(c.getId());
        dto.setCodigo(c.getCodigo());
        dto.setNombre(c.getNombre());
        dto.setDescripcion(c.getDescripcion());
        if (c.getTipo() != null) {
            dto.setTipo(c.getTipo().name());
        }
        return dto;
    }
}
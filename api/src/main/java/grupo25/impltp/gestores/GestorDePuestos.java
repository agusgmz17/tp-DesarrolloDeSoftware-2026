package grupo25.impltp.gestores;

import grupo25.impltp.dao.PuestoDAO;
import grupo25.impltp.dto.PuestoCompetenciaDTO;
import grupo25.impltp.dto.PuestoDTO;
import grupo25.impltp.entidades.Puesto;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GestorDePuestos {

    private final PuestoDAO puestoDAO;
    private final GestorAuditoria gestorAuditoria;

    @Transactional
    public void darAltaPuesto(PuestoDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Los datos del puesto son obligatorios.");
        }

        String codigo = normalizarMayusculas(dto.getCodigo());
        String nombrePuesto = normalizarMayusculas(dto.getNombrePuesto());
        String descripcion = normalizarMayusculas(dto.getDescripcion());
        String empresa = normalizarMayusculas(dto.getEmpresa());
        List<PuestoCompetenciaDTO> competencias = dto.getCompetencias();

        if (codigo.isBlank() || nombrePuesto.isBlank() || descripcion.isBlank() || empresa.isBlank()) {
            throw new IllegalArgumentException("Debe completar código, nombre del puesto, descripción y empresa.");
        }

        if (competencias == null || competencias.isEmpty()) {
            throw new IllegalArgumentException("Debe asociar al menos una competencia al puesto.");
        }

        boolean existeDuplicado = puestoDAO.findAll().stream()
                .filter(p -> p.getEliminado() == null || !p.getEliminado())
                .anyMatch(p ->
                        codigo.equalsIgnoreCase(p.getCodigo()) ||
                                nombrePuesto.equalsIgnoreCase(p.getNombrePuesto())
                );

        if (existeDuplicado) {
            throw new IllegalArgumentException("Ya existe un puesto con ese código y/o nombre.");
        }

        Set<Long> competenciasVistas = new HashSet<>();
        for (PuestoCompetenciaDTO item : competencias) {
            if (item == null || item.getIdCompetencia() == null) {
                throw new IllegalArgumentException("Cada característica del puesto debe indicar una competencia válida.");
            }
            if (!competenciasVistas.add(item.getIdCompetencia())) {
                throw new IllegalArgumentException("Cada competencia puede existir una sola vez para cada puesto.");
            }
            Double ponderacion = item.getPonderacionRequerida();
            if (ponderacion == null || ponderacion < 0.0 || ponderacion > 10.0) {
                throw new IllegalArgumentException("La ponderación requerida debe estar entre 0 y 10.");
            }
        }

        Puesto puesto = new Puesto();
        puesto.setCodigo(codigo);
        puesto.setNombrePuesto(nombrePuesto);
        puesto.setDescripcion(descripcion);
        puesto.setEliminado(false);

        puestoDAO.save(puesto);

        if (gestorAuditoria != null) {
            gestorAuditoria.registrarOperacion(nombrePuesto, "ALTA_PUESTO", "Puesto");
        }
    }

    private String normalizarMayusculas(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
    }
}
package grupo25.impltp.gestores;

import grupo25.impltp.dao.CompetenciaDAO;
import grupo25.impltp.dao.FactorDAO;
import grupo25.impltp.dto.FactorDTO;
import grupo25.impltp.entidades.Competencia;
import grupo25.impltp.entidades.Factor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class GestorFactor {

    private final FactorDAO factorDAO;
    private final CompetenciaDAO competenciaDAO;
    private final GestorAuditoria gestorAuditoria;

    public GestorFactor(FactorDAO factorDAO, CompetenciaDAO competenciaDAO, GestorAuditoria gestorAuditoria) {
        this.factorDAO = factorDAO;
        this.competenciaDAO = competenciaDAO;
        this.gestorAuditoria = gestorAuditoria;
    }

    @Transactional(readOnly = true)
    public List<Competencia> obtenerCompetenciasActivas() {
        return competenciaDAO.findByEliminadoFalse();
    }

    @Transactional
    public ResultadoAltaFactor crearFactor(FactorDTO dto, String usuario) {
        String codigo = (dto.getCodigo() != null) ? dto.getCodigo().trim() : "";
        String nombre = (dto.getNombre() != null) ? dto.getNombre().trim() : "";
        String descripcion = (dto.getDescripcion() != null) ? dto.getDescripcion().trim() : "";
        Long idCompetencia = dto.getIdCompetencia();
        Integer nroOrden = dto.getNroOrden();

        // Flujo alternativo 2.A: validar TODAS las omisiones juntas
        List<String> errores = new ArrayList<>();
        if (codigo.isEmpty()) {
            errores.add("Debe ingresar el Código.");
        }
        if (nombre.isEmpty()) {
            errores.add("Debe ingresar el Nombre.");
        }
        if (descripcion.isEmpty()) {
            errores.add("Debe ingresar la Descripción.");
        }
        if (idCompetencia == null) {
            errores.add("Debe seleccionar una Competencia.");
        }
        if (nroOrden == null) {
            errores.add("Debe seleccionar un Nro. de orden.");
        }

        if (!errores.isEmpty()) {
            return ResultadoAltaFactor.conErrores(errores);
        }

        // Validar que la competencia exista y esté activa
        Optional<Competencia> optCompetencia = competenciaDAO.findByIdAndEliminadoFalse(idCompetencia);
        if (optCompetencia.isEmpty()) {
            errores.add("La competencia seleccionada no existe o fue eliminada.");
            return ResultadoAltaFactor.conErrores(errores);
        }

        // Flujo alternativo 2.B: código y/o nombre ya existente
        boolean existeCodigo = factorDAO.existsByCodigoIgnoreCaseAndEliminadoFalse(codigo);
        boolean existeNombre = factorDAO.existsByNombreIgnoreCaseAndEliminadoFalse(nombre);

        if (existeCodigo && existeNombre) {
            errores.add("El código \"" + codigo + "\" y el nombre \"" + nombre + "\" ya existen en el sistema.");
        } else if (existeCodigo) {
            errores.add("El código \"" + codigo + "\" ya existe en el sistema.");
        } else if (existeNombre) {
            errores.add("El nombre \"" + nombre + "\" ya existe en el sistema.");
        }

        // Flujo alternativo 2.C: nro de orden ya existente para la competencia seleccionada
        if (factorDAO.existsByCompetenciaIdAndNroOrdenAndEliminadoFalse(idCompetencia, nroOrden)) {
            errores.add("El número de orden " + nroOrden + " ya existe para la competencia seleccionada.");
        }

        if (!errores.isEmpty()) {
            return ResultadoAltaFactor.conErrores(errores);
        }

        // Paso 3: registrar el factor
        Factor nuevoFactor = new Factor();
        nuevoFactor.setCodigo(codigo);
        nuevoFactor.setNombre(nombre);
        nuevoFactor.setDescripcion(descripcion);
        nuevoFactor.setNroOrden(nroOrden);
        nuevoFactor.setCompetencia(optCompetencia.get());
        nuevoFactor.setEliminado(false);

        Factor guardado = factorDAO.save(nuevoFactor);

        gestorAuditoria.registrarOperacion(
                usuario,
                "ALTA Factor",
                "Factor: " + guardado.getNombre() + " (Código: " + guardado.getCodigo() + ", ID: " + guardado.getId() + ")"
        );

        return ResultadoAltaFactor.exitoso(guardado.getNombre());
    }

    public static class ResultadoAltaFactor {
        private final boolean exito;
        private final String nombreFactor;
        private final List<String> errores;

        private ResultadoAltaFactor(boolean exito, String nombreFactor, List<String> errores) {
            this.exito = exito;
            this.nombreFactor = nombreFactor;
            this.errores = errores;
        }

        public static ResultadoAltaFactor exitoso(String nombreFactor) {
            return new ResultadoAltaFactor(true, nombreFactor, Collections.emptyList());
        }

        public static ResultadoAltaFactor conErrores(List<String> errores) {
            return new ResultadoAltaFactor(false, null, errores);
        }

        public boolean isExito() {
            return exito;
        }

        public String getNombreFactor() {
            return nombreFactor;
        }

        public List<String> getErrores() {
            return errores;
        }
    }
}
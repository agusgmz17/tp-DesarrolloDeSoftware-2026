package grupo25.impltp.servicios;

import grupo25.impltp.entidades.OpcionDeRespuesta;
import grupo25.impltp.excepciones.ValidacionException;

import java.util.ArrayList;
import java.util.List;

/**
 * Patrón Builder (creacional) para construir instancias válidas de {@link OpcionDeRespuesta},
 * garantizando la normalización a mayúsculas y la validación de campos obligatorios antes de instanciar.
 */
public class OpcionDeRespuestaBuilder {

    private String nombre;
    private String descripcion;

    public OpcionDeRespuestaBuilder conNombre(String nombre) {
        this.nombre = normalizar(nombre);
        return this;
    }

    public OpcionDeRespuestaBuilder conDescripcion(String descripcion) {
        this.descripcion = normalizar(descripcion);
        return this;
    }

    /**
     * Valida los atributos cargados y construye una nueva {@link OpcionDeRespuesta} activa.
     *
     * @return entidad lista para persistir
     * @throws ValidacionException si falta algún campo obligatorio
     */
    public OpcionDeRespuesta build() {
        List<String> omisiones = new ArrayList<>();
        if (nombre == null || nombre.isEmpty()) {
            omisiones.add("Debe ingresar el nombre de la opción de respuesta.");
        }
        if (descripcion == null || descripcion.isEmpty()) {
            omisiones.add("Debe ingresar la descripción de la opción de respuesta.");
        }
        if (!omisiones.isEmpty()) {
            throw new ValidacionException("Debe completar todos los campos obligatorios.", omisiones);
        }

        OpcionDeRespuesta opcion = new OpcionDeRespuesta();
        opcion.setNombre(nombre);
        opcion.setDescripcion(descripcion);
        opcion.setEliminado(false);
        return opcion;
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase();
    }
}
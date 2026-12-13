package grupo25.impltp.servicios;

import grupo25.impltp.dto.CandidatoDTO;

import java.io.InputStream;
import java.util.List;

/**
 * Estrategia de lectura del archivo de candidatos del CU006. Hoy hay una sola implementación
 * (CSV); si el sistema de gestión de candidatos cambiara de formato, se agrega otra sin tocar
 * {@code GestorCandidatos} (patrón Strategy).
 */
public interface ParserImportacionCandidatos {

    /**
     * Lee y valida todo el archivo.
     *
     * @param archivo contenido del archivo
     * @return un {@link CandidatoDTO} por fila, en el orden del archivo
     * @throws grupo25.impltp.excepciones.ImportacionInvalidaException si faltan columnas o alguna fila es inválida
     */
    List<CandidatoDTO> leer(InputStream archivo);
}

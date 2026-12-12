package grupo25.impltp.gestores;

import grupo25.impltp.dao.CandidatosDAO;
import grupo25.impltp.dto.CandidatoDTO;
import grupo25.impltp.dto.ResultadoImportacionDTO;
import grupo25.impltp.entidades.Candidato;
import grupo25.impltp.servicios.ParserImportacionCandidatos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Lógica de negocio de candidatos. Implementa la importación (CU006) y la búsqueda
 * para evaluar (CU025).
 */
@Service
public class GestorCandidatos {

    private final CandidatosDAO candidatosDAO;
    private final ParserImportacionCandidatos parser;

    public GestorCandidatos(CandidatosDAO candidatosDAO, ParserImportacionCandidatos parser) {
        this.candidatosDAO = candidatosDAO;
        this.parser = parser;
    }

    /**
     * Importa los candidatos de un archivo (CU006). La clave de cada fila es el nro de candidato:
     * <ul>
     *   <li>no existe y {@code Eliminado=False} &rarr; se crea;</li>
     *   <li>existe y {@code Eliminado=False} &rarr; se actualizan sus datos (si estaba dado de baja, se reactiva);</li>
     *   <li>{@code Eliminado=True} &rarr; baja lógica, solo si estaba activo (si no existe, se ignora).</li>
     * </ul>
     * Es todo o nada: si el archivo tiene alguna fila inválida el parser lanza una excepción antes de
     * tocar la base, y si falla el guardado la transacción se revierte.
     *
     * @param archivo contenido del archivo a importar
     * @return cantidad de candidatos creados, actualizados y eliminados
     * @throws IllegalArgumentException si el archivo está vacío o tiene filas inválidas
     */
    @Transactional
    public ResultadoImportacionDTO importarCandidatos(InputStream archivo) {
        List<CandidatoDTO> filas = parser.leer(archivo);
        if (filas.isEmpty()) {
            throw new IllegalArgumentException("El archivo no contiene candidatos para importar.");
        }

        Map<String, Candidato> existentes = candidatosDAO
                .findAllById(filas.stream().map(CandidatoDTO::getNroCandidato).toList())
                .stream()
                .collect(Collectors.toMap(Candidato::getNroCandidato, Function.identity()));

        List<Candidato> aGuardar = new ArrayList<>();
        int creados = 0;
        int actualizados = 0;
        int eliminados = 0;

        for (CandidatoDTO fila : filas) {
            Candidato actual = existentes.get(fila.getNroCandidato());

            if (Boolean.TRUE.equals(fila.getEliminado())) {
                if (actual != null && !Boolean.TRUE.equals(actual.getEliminado())) {
                    actual.setEliminado(true);
                    aGuardar.add(actual);
                    eliminados++;
                }
            } else if (actual == null) {
                Candidato nuevo = new Candidato();
                nuevo.setNroCandidato(fila.getNroCandidato());
                copiarDatos(fila, nuevo);
                aGuardar.add(nuevo);
                creados++;
            } else {
                copiarDatos(fila, actual);
                aGuardar.add(actual);
                actualizados++;
            }
        }

        candidatosDAO.saveAll(aGuardar);
        return new ResultadoImportacionDTO(creados, actualizados, eliminados);
    }

    /**
     * CU025, paso 3: candidatos no eliminados cuyo apellido, nombre y/o número CONTIENEN el texto
     * indicado (sin distinguir mayúsculas). Sin filtros devuelve todos.
     */
    @Transactional(readOnly = true)
    public List<CandidatoDTO> buscarCandidatos(String apellido, String nombre, String nroCandidato) {
        return candidatosDAO.buscarPorFiltros(normalizar(apellido), normalizar(nombre), normalizar(nroCandidato))
                .stream()
                .map(GestorCandidatos::aDto)
                .toList();
    }

    static CandidatoDTO aDto(Candidato c) {
        CandidatoDTO dto = new CandidatoDTO();
        dto.setNroCandidato(c.getNroCandidato());
        dto.setApellido(c.getApellido());
        dto.setNombre(c.getNombre());
        dto.setTipoDocumento(c.getTipoDocumento());
        dto.setNroDocumento(c.getNroDocumento());
        dto.setFechaNacimiento(c.getFechaNacimiento());
        dto.setGenero(c.getGenero());
        dto.setNacionalidad(c.getNacionalidad());
        dto.setEmail(c.getEmail());
        dto.setEscolaridad(c.getEscolaridad());
        return dto;
    }

    private static String normalizar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    private void copiarDatos(CandidatoDTO origen, Candidato destino) {
        destino.setApellido(origen.getApellido());
        destino.setNombre(origen.getNombre());
        destino.setTipoDocumento(origen.getTipoDocumento());
        destino.setNroDocumento(origen.getNroDocumento());
        destino.setFechaNacimiento(origen.getFechaNacimiento());
        destino.setGenero(origen.getGenero());
        destino.setNacionalidad(origen.getNacionalidad());
        destino.setEmail(origen.getEmail());
        destino.setEscolaridad(origen.getEscolaridad());
        destino.setEliminado(false);
    }
}

package grupo25.impltp.controladores.api;

import grupo25.impltp.dto.CandidatoDTO;
import grupo25.impltp.dto.ResultadoImportacionDTO;
import grupo25.impltp.gestores.GestorCandidatos;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;

/**
 * Endpoints REST de candidatos. Solo traduce HTTP a {@link GestorCandidatos}; sin anotación
 * {@code @RequiereRol} exige un consultor autenticado (ver {@code AuthInterceptor}).
 */
@RestController
@RequestMapping("/api/candidatos")
public class CandidatoApiController {

    private final GestorCandidatos gestorCandidatos;

    public CandidatoApiController(GestorCandidatos gestorCandidatos) {
        this.gestorCandidatos = gestorCandidatos;
    }

    /**
     * CU025, paso 3: busca candidatos por apellido, nombre y/o número (criterio "contiene").
     * Sin filtros devuelve todos los candidatos vigentes.
     */
    @GetMapping
    public List<CandidatoDTO> buscar(@RequestParam(required = false) String apellido,
                                     @RequestParam(required = false) String nombre,
                                     @RequestParam(required = false) String nroCandidato) {
        return gestorCandidatos.buscarCandidatos(apellido, nombre, nroCandidato);
    }

    /**
     * CU006: importa candidatos desde un CSV ({@code multipart/form-data}, parte {@code archivo}).
     *
     * @return {@code 200} con creados / actualizados / eliminados; {@code 400} con el detalle por fila
     *         si el archivo es inválido (no se importa nada)
     */
    @PostMapping(value = "/importar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResultadoImportacionDTO importar(
            @RequestParam(value = "archivo", required = false) MultipartFile archivo) throws IOException {
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar un archivo CSV.");
        }
        String nombre = archivo.getOriginalFilename();
        if (nombre == null || !nombre.toLowerCase(Locale.ROOT).endsWith(".csv")) {
            throw new IllegalArgumentException("El archivo debe tener formato CSV (.csv).");
        }
        try (InputStream contenido = archivo.getInputStream()) {
            return gestorCandidatos.importarCandidatos(contenido);
        }
    }
}

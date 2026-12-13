package grupo25.impltp.servicios;

import grupo25.impltp.dto.CandidatoDTO;
import grupo25.impltp.excepciones.ImportacionInvalidaException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Lee el CSV del CU006: separador {@code ;}, primera fila con los nombres de las columnas.
 *
 * <p>Las columnas se reconocen por nombre (no por posición) ignorando mayúsculas, tildes y
 * espacios, y se aceptan archivos UTF-8 (con o sin BOM) o Windows-1252 (el "CSV" de Excel).
 * Valida <em>todo</em> el archivo antes de devolver nada, de modo que el gestor nunca importa
 * un archivo a medias.</p>
 */
@Component
public class ParserCsvCandidatos implements ParserImportacionCandidatos {

    private static final char SEPARADOR = ';';
    private static final Charset WINDOWS_1252 = Charset.forName("windows-1252");
    private static final Set<String> TIPOS_DOCUMENTO = Set.of("DNI", "LE", "LC", "PP");
    private static final Set<String> GENEROS = Set.of("H", "M");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern NRO_DOCUMENTO = Pattern.compile("^[A-Za-z0-9]{1,20}$");
    private static final LocalDate FECHA_MINIMA = LocalDate.of(1900, 1, 1);

    private static final List<String> CAMPOS = List.of("nroCandidato", "apellido", "nombre", "nroDocumento",
            "tipoDocumento", "fechaNacimiento", "genero", "nacionalidad", "email", "escolaridad", "eliminado");

    private static final Map<String, String> ETIQUETAS = Map.ofEntries(
            Map.entry("nroCandidato", "Nro candidato"), Map.entry("apellido", "Apellido"),
            Map.entry("nombre", "Nombre"), Map.entry("nroDocumento", "Nro documento"),
            Map.entry("tipoDocumento", "Tipo documento"), Map.entry("fechaNacimiento", "Fecha de nacimiento"),
            Map.entry("genero", "Género"), Map.entry("nacionalidad", "Nacionalidad"),
            Map.entry("email", "Email"), Map.entry("escolaridad", "Escolaridad"),
            Map.entry("eliminado", "Eliminado"));

    /** Nombre de columna normalizado (sin tildes, espacios ni símbolos) -> campo. */
    private static final Map<String, String> ALIAS = Map.ofEntries(
            Map.entry("nrocandidato", "nroCandidato"), Map.entry("ncandidato", "nroCandidato"),
            Map.entry("numerocandidato", "nroCandidato"), Map.entry("apellido", "apellido"),
            Map.entry("nombre", "nombre"), Map.entry("nrodocumento", "nroDocumento"),
            Map.entry("numerodocumento", "nroDocumento"), Map.entry("tipodocumento", "tipoDocumento"),
            Map.entry("fechanacimiento", "fechaNacimiento"), Map.entry("fechadenacimiento", "fechaNacimiento"),
            Map.entry("genero", "genero"), Map.entry("nacionalidad", "nacionalidad"),
            Map.entry("email", "email"), Map.entry("escolaridad", "escolaridad"),
            Map.entry("eliminado", "eliminado"));

    @Override
    public List<CandidatoDTO> leer(InputStream archivo) {
        String[] lineas = decodificar(leerBytes(archivo)).split("\\R", -1);

        int filaEncabezado = primeraFilaNoVacia(lineas);
        if (filaEncabezado < 0) {
            throw new ImportacionInvalidaException("El archivo está vacío.", List.of());
        }
        Map<String, Integer> columnas = ubicarColumnas(dividir(lineas[filaEncabezado]));

        List<String> errores = new ArrayList<>();
        List<CandidatoDTO> candidatos = new ArrayList<>();
        Map<String, Integer> filaDeCadaNumero = new HashMap<>();

        for (int i = filaEncabezado + 1; i < lineas.length; i++) {
            if (lineas[i].isBlank()) {
                continue;
            }
            int numeroFila = i + 1; // misma numeración que ve el usuario en Excel o en el editor
            List<String> problemas = new ArrayList<>();
            CandidatoDTO candidato = armarCandidato(dividir(lineas[i]), columnas, problemas);

            String nro = candidato.getNroCandidato();
            if (!nro.isEmpty()) {
                Integer anterior = filaDeCadaNumero.putIfAbsent(nro, numeroFila);
                if (anterior != null) {
                    problemas.add("el Nro candidato " + nro + " ya aparece en la fila " + anterior);
                }
            }

            if (problemas.isEmpty()) {
                candidatos.add(candidato);
            } else {
                errores.add("Fila " + numeroFila + ": " + String.join("; ", problemas) + ".");
            }
        }

        if (!errores.isEmpty()) {
            throw ImportacionInvalidaException.filasInvalidas(errores);
        }
        return candidatos;
    }

    private Map<String, Integer> ubicarColumnas(List<String> encabezado) {
        Map<String, Integer> columnas = new HashMap<>();
        for (int i = 0; i < encabezado.size(); i++) {
            String campo = ALIAS.get(normalizar(encabezado.get(i)));
            if (campo != null) {
                columnas.putIfAbsent(campo, i);
            }
        }
        List<String> faltantes = CAMPOS.stream()
                .filter(c -> !columnas.containsKey(c))
                .map(ETIQUETAS::get)
                .toList();
        if (!faltantes.isEmpty()) {
            throw new ImportacionInvalidaException(
                    "El archivo no tiene las columnas obligatorias: " + String.join(", ", faltantes)
                            + ". Verifique que el separador sea punto y coma (;) y que la primera fila tenga los nombres de las columnas.",
                    List.of());
        }
        return columnas;
    }

    private CandidatoDTO armarCandidato(List<String> celdas, Map<String, Integer> columnas, List<String> problemas) {
        CandidatoDTO dto = new CandidatoDTO();

        dto.setNroCandidato(valor(celdas, columnas, "nroCandidato"));
        if (dto.getNroCandidato().isEmpty()) {
            problemas.add("el Nro candidato es obligatorio");
        }

        String eliminado = valor(celdas, columnas, "eliminado");
        if (eliminado.equalsIgnoreCase("true")) {
            dto.setEliminado(true);
        } else if (eliminado.equalsIgnoreCase("false")) {
            dto.setEliminado(false);
        } else {
            problemas.add("Eliminado debe ser True o False");
        }

        // Una baja solo necesita identificar al candidato: el resto de los datos no se valida.
        if (Boolean.TRUE.equals(dto.getEliminado())) {
            return dto;
        }

        dto.setApellido(obligatorio(celdas, columnas, "apellido", "Apellido", problemas));
        dto.setNombre(obligatorio(celdas, columnas, "nombre", "Nombre", problemas));

        String tipo = valor(celdas, columnas, "tipoDocumento").toUpperCase(Locale.ROOT);
        if (!TIPOS_DOCUMENTO.contains(tipo)) {
            problemas.add("el Tipo de documento debe ser DNI, LE, LC o PP");
        }
        dto.setTipoDocumento(tipo);

        String nroDocumento = valor(celdas, columnas, "nroDocumento");
        if (!NRO_DOCUMENTO.matcher(nroDocumento).matches()) {
            problemas.add("el Nro de documento es obligatorio y debe ser alfanumérico (hasta 20 caracteres)");
        }
        dto.setNroDocumento(nroDocumento);

        dto.setFechaNacimiento(fecha(valor(celdas, columnas, "fechaNacimiento"), problemas));

        String genero = valor(celdas, columnas, "genero").toUpperCase(Locale.ROOT);
        if (!GENEROS.contains(genero)) {
            problemas.add("el Género debe ser H o M");
        }
        dto.setGenero(genero);

        String email = valor(celdas, columnas, "email");
        if (!email.isEmpty() && !EMAIL.matcher(email).matches()) {
            problemas.add("el Email no tiene un formato válido");
        }
        dto.setEmail(vacioANulo(email));
        dto.setNacionalidad(vacioANulo(valor(celdas, columnas, "nacionalidad")));
        dto.setEscolaridad(vacioANulo(valor(celdas, columnas, "escolaridad")));
        return dto;
    }

    private Date fecha(String texto, List<String> problemas) {
        try {
            LocalDate fecha = LocalDate.parse(texto); // aaaa-mm-dd
            if (fecha.isBefore(FECHA_MINIMA) || fecha.isAfter(LocalDate.now())) {
                problemas.add("la Fecha de nacimiento no es razonable (" + texto + ")");
                return null;
            }
            return Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
        } catch (DateTimeException e) {
            problemas.add("la Fecha de nacimiento debe tener el formato aaaa-mm-dd");
            return null;
        }
    }

    private String obligatorio(List<String> celdas, Map<String, Integer> columnas, String campo,
                               String etiqueta, List<String> problemas) {
        String valor = valor(celdas, columnas, campo);
        if (valor.isEmpty()) {
            problemas.add("el campo " + etiqueta + " es obligatorio");
        }
        return valor;
    }

    private String valor(List<String> celdas, Map<String, Integer> columnas, String campo) {
        int posicion = columnas.get(campo);
        return posicion < celdas.size() ? celdas.get(posicion) : "";
    }

    private String vacioANulo(String texto) {
        return texto.isEmpty() ? null : texto;
    }

    private int primeraFilaNoVacia(String[] lineas) {
        for (int i = 0; i < lineas.length; i++) {
            if (!lineas[i].isBlank()) {
                return i;
            }
        }
        return -1;
    }

    /** Divide una línea por {@code ;} respetando los campos entre comillas dobles. */
    private List<String> dividir(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean entreComillas = false;
        for (int i = 0; i < linea.length(); i++) {
            char ch = linea.charAt(i);
            if (ch == '"') {
                if (entreComillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    actual.append('"');
                    i++;
                } else {
                    entreComillas = !entreComillas;
                }
            } else if (ch == SEPARADOR && !entreComillas) {
                campos.add(actual.toString().trim());
                actual.setLength(0);
            } else {
                actual.append(ch);
            }
        }
        campos.add(actual.toString().trim());
        return campos;
    }

    private static String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^A-Za-z0-9]", "")
                .toLowerCase(Locale.ROOT);
    }

    private byte[] leerBytes(InputStream archivo) {
        try {
            return archivo.readAllBytes();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el archivo. Intente nuevamente.", e);
        }
    }

    /** UTF-8 (con o sin BOM); si los bytes no son UTF-8 válido se asume Windows-1252. */
    private String decodificar(byte[] bytes) {
        int inicio = bytes.length >= 3 && (bytes[0] & 0xFF) == 0xEF && (bytes[1] & 0xFF) == 0xBB
                && (bytes[2] & 0xFF) == 0xBF ? 3 : 0;
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes, inicio, bytes.length - inicio))
                    .toString();
        } catch (CharacterCodingException e) {
            return new String(bytes, inicio, bytes.length - inicio, WINDOWS_1252);
        }
    }
}

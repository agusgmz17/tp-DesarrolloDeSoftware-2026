package grupo25.impltp.dto;

/** Planilla con candidatos y claves lista para descargar. */
public record ArchivoExcelDTO(String nombre, byte[] contenido) {
}

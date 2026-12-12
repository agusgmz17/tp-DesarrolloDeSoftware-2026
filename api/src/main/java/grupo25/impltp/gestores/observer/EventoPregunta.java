package grupo25.impltp.gestores.observer;

public record EventoPregunta(
        TipoEventoPregunta tipo,
        String usuario,
        Integer idPregunta,
        String nombrePregunta
) {
    public String detalleAuditoria() {
        return "Pregunta: " + nombrePregunta + " (ID: " + idPregunta + ")";
    }
}
package grupo25.impltp.gestores.observer;

public enum TipoEventoPregunta {
    ALTA("ALTA Pregunta"),
    MODIFICACION("MODIFICACION Pregunta"),
    BAJA("BAJA Pregunta");

    private final String accionAuditoria;

    TipoEventoPregunta(String accionAuditoria) {
        this.accionAuditoria = accionAuditoria;
    }

    public String getAccionAuditoria() {
        return accionAuditoria;
    }
}
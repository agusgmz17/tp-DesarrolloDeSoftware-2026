package grupo25.impltp.dto;

public class CandidatoClaveDTO {
    private String nroCandidato;
    private String apellido;
    private String nombre;
    private String tipoDocumento;
    private String nroDocumento;
    private String claveIngreso;

    public CandidatoClaveDTO() {
    }

    public CandidatoClaveDTO(String nroCandidato, String apellido, String nombre,
                             String tipoDocumento, String nroDocumento, String claveIngreso) {
        this.nroCandidato = nroCandidato;
        this.apellido = apellido;
        this.nombre = nombre;
        this.tipoDocumento = tipoDocumento;
        this.nroDocumento = nroDocumento;
        this.claveIngreso = claveIngreso;
    }

    public String getNroCandidato() {
        return nroCandidato;
    }

    public void setNroCandidato(String nroCandidato) {
        this.nroCandidato = nroCandidato;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getNroDocumento() {
        return nroDocumento;
    }

    public void setNroDocumento(String nroDocumento) {
        this.nroDocumento = nroDocumento;
    }

    public String getClaveIngreso() {
        return claveIngreso;
    }

    public void setClaveIngreso(String claveIngreso) {
        this.claveIngreso = claveIngreso;
    }
}
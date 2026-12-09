package grupo25.impltp.dto;
import java.util.List;

public class OrdenMeritoDTO {
    private String nombrePuesto;
    private List<CandidatoMeritoDTO> candidatos;

    public String getNombrePuesto() {
        return nombrePuesto;
    }

    public void setNombrePuesto(String nombrePuesto) {
        this.nombrePuesto = nombrePuesto;
    }

    public List<CandidatoMeritoDTO> getCandidatos() {
        return candidatos;
    }

    public void setCandidatos(List<CandidatoMeritoDTO> candidatos) {
        this.candidatos = candidatos;
    }
}

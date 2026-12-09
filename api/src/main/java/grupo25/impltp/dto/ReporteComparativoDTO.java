package grupo25.impltp.dto;
import java.util.List;

public class ReporteComparativoDTO {
    private String nombrePuesto;
    private String nombreCandidato;
    private List<ComparativoCompetenciaDTO> competencias;

    public String getNombrePuesto() {
        return nombrePuesto;
    }

    public void setNombrePuesto(String nombrePuesto) {
        this.nombrePuesto = nombrePuesto;
    }

    public String getNombreCandidato() {
        return nombreCandidato;
    }

    public void setNombreCandidato(String nombreCandidato) {
        this.nombreCandidato = nombreCandidato;
    }

    public List<ComparativoCompetenciaDTO> getCompetencias() {
        return competencias;
    }

    public void setCompetencias(List<ComparativoCompetenciaDTO> competencias) {
        this.competencias = competencias;
    }
}

package grupo25.impltp.dto;

public class PuestoCompetenciaDTO {
    private Long idCompetencia;
    private String nombreCompetencia;
    private Double ponderacionRequerida;

    public Long getIdCompetencia() {
        return idCompetencia;
    }

    public void setIdCompetencia(Long idCompetencia) {
        this.idCompetencia = idCompetencia;
    }

    public String getNombreCompetencia() {
        return nombreCompetencia;
    }

    public void setNombreCompetencia(String nombreCompetencia) {
        this.nombreCompetencia = nombreCompetencia;
    }

    public Double getPonderacionRequerida() {
        return ponderacionRequerida;
    }

    public void setPonderacionRequerida(Double ponderacionRequerida) {
        this.ponderacionRequerida = ponderacionRequerida;
    }
}

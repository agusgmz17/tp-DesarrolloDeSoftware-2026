package grupo25.impltp.dto;

public class ComparativoCompetenciaDTO {
    private String nombreCompetencia;
    private Double ponderacionRequerida;
    private Double puntajeObtenido;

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

    public Double getPuntajeObtenido() {
        return puntajeObtenido;
    }

    public void setPuntajeObtenido(Double puntajeObtenido) {
        this.puntajeObtenido = puntajeObtenido;
    }
}

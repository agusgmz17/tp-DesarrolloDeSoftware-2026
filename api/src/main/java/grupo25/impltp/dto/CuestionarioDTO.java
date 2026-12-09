package grupo25.impltp.dto;
import java.util.List;

public class CuestionarioDTO {
    private Long idCuestionario;
    private String nombrePuesto;
    private String estado;
    private Integer cantidadPreguntas;
    private List<PreguntaDTO> preguntas;
    private Integer bloqueActual;
    private Integer totalBloques;

    public Long getIdCuestionario() {
        return idCuestionario;
    }

    public void setIdCuestionario(Long idCuestionario) {
        this.idCuestionario = idCuestionario;
    }

    public String getNombrePuesto() {
        return nombrePuesto;
    }

    public void setNombrePuesto(String nombrePuesto) {
        this.nombrePuesto = nombrePuesto;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Integer getCantidadPreguntas() {
        return cantidadPreguntas;
    }

    public void setCantidadPreguntas(Integer cantidadPreguntas) {
        this.cantidadPreguntas = cantidadPreguntas;
    }

    public List<PreguntaDTO> getPreguntas() {
        return preguntas;
    }

    public void setPreguntas(List<PreguntaDTO> preguntas) {
        this.preguntas = preguntas;
    }

    public Integer getBloqueActual() {
        return bloqueActual;
    }

    public void setBloqueActual(Integer bloqueActual) {
        this.bloqueActual = bloqueActual;
    }

    public Integer getTotalBloques() {
        return totalBloques;
    }

    public void setTotalBloques(Integer totalBloques) {
        this.totalBloques = totalBloques;
    }
}

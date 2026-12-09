package grupo25.impltp.dto;
import java.util.List;

public class PuestoDTO {
    private Long id;
    private String codigo;
    private String nombrePuesto;
    private String descripcion;
    private String empresa;
    private List<PuestoCompetenciaDTO> competencias;

    private Integer cantidadCandidatos;
    private Integer evaluacionesCompletas;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombrePuesto() {
        return nombrePuesto;
    }

    public void setNombrePuesto(String nombrePuesto) {
        this.nombrePuesto = nombrePuesto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getEmpresa() {
        return empresa;
    }

    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    public List<PuestoCompetenciaDTO> getCompetencias() {
        return competencias;
    }

    public void setCompetencias(List<PuestoCompetenciaDTO> competencias) {
        this.competencias = competencias;
    }

    public Integer getCantidadCandidatos() {
        return cantidadCandidatos;
    }

    public void setCantidadCandidatos(Integer cantidadCandidatos) {
        this.cantidadCandidatos = cantidadCandidatos;
    }

    public Integer getEvaluacionesCompletas() {
        return evaluacionesCompletas;
    }

    public void setEvaluacionesCompletas(Integer evaluacionesCompletas) {
        this.evaluacionesCompletas = evaluacionesCompletas;
    }
}
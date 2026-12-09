package grupo25.impltp.dto;
import java.util.List;

public class CompetenciaDTO {
    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private String tipo;
    private List<FactorDTO> factores;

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

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public List<FactorDTO> getFactores() {
        return factores;
    }

    public void setFactores(List<FactorDTO> factores) {
        this.factores = factores;
    }
}

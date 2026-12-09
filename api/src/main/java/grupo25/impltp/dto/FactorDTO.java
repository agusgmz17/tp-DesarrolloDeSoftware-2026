package grupo25.impltp.dto;

public class FactorDTO {
    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Integer nroOrden;
    private String nombreCompetencia;
    private Long idCompetencia; // NUEVO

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

    public Integer getNroOrden() {
        return nroOrden;
    }

    public void setNroOrden(Integer nroOrden) {
        this.nroOrden = nroOrden;
    }

    public String getNombreCompetencia() {
        return nombreCompetencia;
    }

    public void setNombreCompetencia(String nombreCompetencia) {
        this.nombreCompetencia = nombreCompetencia;
    }


    public Long getIdCompetencia() {
        return idCompetencia;
    }


    public void setIdCompetencia(Long idCompetencia) {
        this.idCompetencia = idCompetencia;
    }
}
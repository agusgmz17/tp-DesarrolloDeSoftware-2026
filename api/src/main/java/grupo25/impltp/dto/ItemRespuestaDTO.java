package grupo25.impltp.dto;

public class ItemRespuestaDTO {
    private Integer orden;
    private String descripcion;
    private Double ponderacion;
    private Long id;
    private Long idOpcionRespuesta;

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Double getPonderacion() {
        return ponderacion;
    }

    public void setPonderacion(Double ponderacion) {
        this.ponderacion = ponderacion;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getIdOpcionRespuesta() {
        return idOpcionRespuesta;
    }

    public void setIdOpcionRespuesta(Long idOpcionRespuesta) {
        this.idOpcionRespuesta = idOpcionRespuesta;
    }
}
package grupo25.impltp.dto;

import java.util.List;

public class PreguntaDTO {
    private Long id;
    private String nombre;
    private String enunciado;
    private String descripcion;
    private Long idFactor;
    private String nombreFactor;
    private String nombreCompetencia;
    private Long idOpcionRespuesta;
    private List<ItemRespuestaDTO> respuestas;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public void setEnunciado(String enunciado) {
        this.enunciado = enunciado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Long getIdFactor() {
        return idFactor;
    }

    public void setIdFactor(Long idFactor) {
        this.idFactor = idFactor;
    }

    public String getNombreFactor() {
        return nombreFactor;
    }

    public void setNombreFactor(String nombreFactor) {
        this.nombreFactor = nombreFactor;
    }

    public String getNombreCompetencia() {
        return nombreCompetencia;
    }

    public void setNombreCompetencia(String nombreCompetencia) {
        this.nombreCompetencia = nombreCompetencia;
    }

    public Long getIdOpcionRespuesta() {
        return idOpcionRespuesta;
    }

    public void setIdOpcionRespuesta(Long idOpcionRespuesta) {
        this.idOpcionRespuesta = idOpcionRespuesta;
    }

    public List<ItemRespuestaDTO> getRespuestas() {
        return respuestas;
    }

    public void setRespuestas(List<ItemRespuestaDTO> respuestas) {
        this.respuestas = respuestas;
    }

}

package grupo25.impltp.entidades;

import jakarta.persistence.*;

@Entity
public class ItemsRespuesta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private Integer orden;
    private Double ponderacion;

    @ManyToOne
    @JoinColumn(name = "id_pregunta")
    private Pregunta pregunta;

    @ManyToOne
    @JoinColumn(name = "id_opcion_respuesta")
    private OpcionDeRespuesta opcionDeRespuesta;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }

    public Double getPonderacion() {
        return ponderacion;
    }

    public void setPonderacion(Double ponderacion) {
        this.ponderacion = ponderacion;
    }

    public Pregunta getPregunta() {
        return pregunta;
    }

    public void setPregunta(Pregunta pregunta) {
        this.pregunta = pregunta;
    }

    public OpcionDeRespuesta getOpcionDeRespuesta() {
        return opcionDeRespuesta;
    }

    public void setOpcionDeRespuesta(OpcionDeRespuesta opcionDeRespuesta) {
        this.opcionDeRespuesta = opcionDeRespuesta;

    }

}
package grupo25.impltp.entidades;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Pregunta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String nombre;
    private String enunciado;
    private String descripcion;
    private Boolean eliminado = false;

    @ManyToOne
    @JoinColumn(name = "id_factor")
    private Factor factor;

    @OneToMany(mappedBy = "pregunta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemsRespuesta> itemsRespuesta = new ArrayList<>();

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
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

    public Boolean getEliminado() {
        return eliminado;
    }

    public void setEliminado(Boolean eliminado) {
        this.eliminado = eliminado;
    }

    public Factor getFactor() {
        return factor;
    }

    public void setFactor(Factor factor) {
        this.factor = factor;
    }

    public List<ItemsRespuesta> getItemsRespuesta() {
        return itemsRespuesta;
    }

    public void setItemsRespuesta(List<ItemsRespuesta> itemsRespuesta) {
        this.itemsRespuesta = itemsRespuesta;
    }

    public void agregarItemRespuesta(ItemsRespuesta item) {
        this.itemsRespuesta.add(item);
        item.setPregunta(this);

    }
}
package grupo25.impltp.dto;
import java.util.List;

public class OpcionDeRespuestaDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private List<ItemRespuestaDTO> items;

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

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<ItemRespuestaDTO> getItems() {
        return items;
    }

    public void setItems(List<ItemRespuestaDTO> items) {
        this.items = items;
    }
}

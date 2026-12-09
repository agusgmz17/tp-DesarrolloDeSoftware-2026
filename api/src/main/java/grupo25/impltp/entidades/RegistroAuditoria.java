package grupo25.impltp.entidades;

import jakarta.persistence.*;
import java.util.Date;

@Entity
public class RegistroAuditoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaHora;

    private String operacionRealizada;
    private String entidadAfectada;

    @ManyToOne
    @JoinColumn(name = "nombre_usuario")
    private Usuario usuario;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(Date fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getOperacionRealizada() {
        return operacionRealizada;
    }

    public void setOperacionRealizada(String operacionRealizada) {
        this.operacionRealizada = operacionRealizada;
    }

    public String getEntidadAfectada() {
        return entidadAfectada;
    }

    public void setEntidadAfectada(String entidadAfectada) {
        this.entidadAfectada = entidadAfectada;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}

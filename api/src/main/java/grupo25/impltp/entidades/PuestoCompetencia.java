package grupo25.impltp.entidades;
import jakarta.persistence.*;

@Entity
public class PuestoCompetencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double ponderacionRequerida;

    @ManyToOne
    @JoinColumn(name = "id_puesto")
    private Puesto puesto;

    @ManyToOne
    @JoinColumn(name = "id_competencia")
    private Competencia competencia;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getPonderacionRequerida() {
        return ponderacionRequerida;
    }

    public void setPonderacionRequerida(Double ponderacionRequerida) {
        this.ponderacionRequerida = ponderacionRequerida;
    }

    public Puesto getPuesto() {
        return puesto;
    }

    public void setPuesto(Puesto puesto) {
        this.puesto = puesto;
    }

    public Competencia getCompetencia() {
        return competencia;
    }

    public void setCompetencia(Competencia competencia) {
        this.competencia = competencia;
    }
}

package grupo25.impltp.gestores.observer;

import grupo25.impltp.gestores.GestorAuditoria;
import org.springframework.stereotype.Component;

/** Rol ObserverConcreto: registra en auditoría cada alta, modificación o baja de Pregunta. */
@Component
public class AuditoriaPreguntaObserver implements ObservadorPregunta {

    private final GestorAuditoria gestorAuditoria;

    public AuditoriaPreguntaObserver(GestorAuditoria gestorAuditoria) {
        this.gestorAuditoria = gestorAuditoria;
    }

    @Override
    public void update(ObservablePregunta observable, EventoPregunta evento) {
        gestorAuditoria.registrarOperacion(
                evento.usuario(),
                evento.tipo().getAccionAuditoria(),
                evento.detalleAuditoria()
        );
    }
}
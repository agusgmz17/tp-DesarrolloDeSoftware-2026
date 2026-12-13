package grupo25.impltp.gestores.observer;

import grupo25.impltp.gestores.GestorAuditoria;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class AuditoriaPreguntaObserverTest {

    @Mock
    private GestorAuditoria gestorAuditoria;

    @InjectMocks
    private AuditoriaPreguntaObserver observer;

    private final ObservablePregunta observable = new ObservablePregunta() {
    };

    @Test
    void registraEnAuditoriaElAltaConElUsuarioYElDetalleDeLaPregunta() {
        observer.update(observable, new EventoPregunta(TipoEventoPregunta.ALTA, "CONSULTOR", 12, "PRIORIZACIÓN"));

        verify(gestorAuditoria).registrarOperacion("CONSULTOR", "ALTA Pregunta", "Pregunta: PRIORIZACIÓN (ID: 12)");
        verifyNoMoreInteractions(gestorAuditoria);
    }

    @Test
    void registraModificacionesYBajasConSuPropiaAccion() {
        observer.update(observable, new EventoPregunta(TipoEventoPregunta.MODIFICACION, "CONSULTOR", 3, "P3"));
        observer.update(observable, new EventoPregunta(TipoEventoPregunta.BAJA, "OTRO", 4, "P4"));

        verify(gestorAuditoria).registrarOperacion("CONSULTOR", "MODIFICACION Pregunta", "Pregunta: P3 (ID: 3)");
        verify(gestorAuditoria).registrarOperacion("OTRO", "BAJA Pregunta", "Pregunta: P4 (ID: 4)");
        verifyNoMoreInteractions(gestorAuditoria);
    }
}

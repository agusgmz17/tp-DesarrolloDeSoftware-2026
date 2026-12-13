package grupo25.impltp.gestores.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Rol Observable: gestiona sus observadores (0..n) y les notifica ante cambios de estado. */
public abstract class ObservablePregunta {

    private final List<ObservadorPregunta> observadores = new CopyOnWriteArrayList<>();
    private final ThreadLocal<Boolean> changed = ThreadLocal.withInitial(() -> false);

    public void addObserver(ObservadorPregunta observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public boolean removeObserver(ObservadorPregunta observador) {
        return observadores.remove(observador);
    }

    protected void setChanged() {
        changed.set(true);
    }

    protected void notifyObservers(EventoPregunta evento) {
        if (!Boolean.TRUE.equals(changed.get())) {
            return;
        }
        try {
            for (ObservadorPregunta observador : observadores) {
                observador.update(this, evento);
            }
        } finally {
            changed.remove();
        }
    }
}
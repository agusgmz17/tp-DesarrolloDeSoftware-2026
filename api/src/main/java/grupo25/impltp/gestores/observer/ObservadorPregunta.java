package grupo25.impltp.gestores.observer;

/** Rol Observer: interfaz que implementan los interesados en cambios sobre Preguntas. */
public interface ObservadorPregunta {
    void update(ObservablePregunta observable, EventoPregunta evento);
}
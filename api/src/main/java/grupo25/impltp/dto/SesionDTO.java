package grupo25.impltp.dto;

/**
 * Estado de la sesión que consume el frontend para decidir qué pantallas mostrar.
 *
 * @param autenticado {@code true} si hay una sesión iniciada
 * @param rol         {@code CONSULTOR}, {@code CANDIDATO} o {@code null} si no hay sesión
 * @param usuario     nombre del consultor autenticado, o {@code null}
 */
public record SesionDTO(boolean autenticado, String rol, String usuario) {

    public static SesionDTO anonima() {
        return new SesionDTO(false, null, null);
    }
}

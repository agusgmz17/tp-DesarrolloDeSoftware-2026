package grupo25.impltp.web;

/**
 * Perfil con el que se autenticó quien está usando el sistema (CU001).
 * <ul>
 *   <li>{@link #CONSULTOR}: ingresó con usuario y contraseña (LDAP).</li>
 *   <li>{@link #CANDIDATO}: ingresó con tipo/nro de documento y clave de su cuestionario.</li>
 * </ul>
 */
public enum RolSesion {
    CONSULTOR,
    CANDIDATO
}

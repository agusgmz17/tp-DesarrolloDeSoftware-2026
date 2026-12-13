package grupo25.impltp.servicios;

import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Directorio LDAP simulado para desarrollo y pruebas (no hay un LDAP real en el TP).
 * Conoce un único consultor: {@code CONSULTOR} / {@code 1234}.
 */
@Service
public class DirectorioLdapSimulado implements DirectorioLdap {

    private static final Map<String, String> CLAVES_POR_UID = Map.of("CONSULTOR", "1234");

    @Override
    public int bind(String dn, String clave) {
        String uid = uidDe(dn);
        String esperada = uid == null ? null : CLAVES_POR_UID.get(uid);
        return esperada != null && esperada.equals(clave) ? RESULTADO_OK : RESULTADO_CREDENCIALES_INVALIDAS;
    }

    /** Extrae el valor del atributo {@code uid} de un DN simple; {@code null} si no lo tiene. */
    private static String uidDe(String dn) {
        if (dn == null || !dn.startsWith("uid=")) {
            return null;
        }
        int coma = dn.indexOf(',');
        return coma < 0 ? dn.substring(4) : dn.substring(4, coma);
    }
}

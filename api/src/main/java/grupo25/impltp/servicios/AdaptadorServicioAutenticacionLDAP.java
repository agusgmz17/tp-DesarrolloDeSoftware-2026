package grupo25.impltp.servicios;

import org.springframework.stereotype.Service;

/**
 * Patrón Adapter (estructural): adapta la API del directorio ({@link DirectorioLdap}: DN y códigos de
 * resultado) al contrato que usan los gestores ({@link ServicioAutenticacionLDAP}: usuario, contraseña,
 * booleano). Si se reemplaza el directorio simulado por uno real, solo cambia la implementación de
 * {@code DirectorioLdap}; {@code GestorAutenticacion} no se entera.
 */
@Service
public class AdaptadorServicioAutenticacionLDAP implements ServicioAutenticacionLDAP {

    /** Base del DN de los consultores en el directorio de la organización. */
    static final String BASE_DN = "ou=consultores,dc=capitalhumano";

    private static final String CARACTERES_ESPECIALES_DN = ",+\"\\<>;=#";

    private final DirectorioLdap directorio;

    public AdaptadorServicioAutenticacionLDAP(DirectorioLdap directorio) {
        this.directorio = directorio;
    }

    @Override
    public Boolean autenticar(String usuario, String contrasenia) {
        if (usuario == null || usuario.isBlank() || contrasenia == null || tieneCaracteresEspeciales(usuario)) {
            return false;
        }
        String dn = "uid=" + usuario + "," + BASE_DN;
        return directorio.bind(dn, contrasenia) == DirectorioLdap.RESULTADO_OK;
    }

    /** Evita armar un DN con un usuario que agregue atributos propios (inyección de DN). */
    private static boolean tieneCaracteresEspeciales(String usuario) {
        return usuario.chars().anyMatch(c -> CARACTERES_ESPECIALES_DN.indexOf(c) >= 0);
    }
}

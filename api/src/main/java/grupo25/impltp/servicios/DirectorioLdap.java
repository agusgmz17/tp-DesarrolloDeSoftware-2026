package grupo25.impltp.servicios;

/**
 * API del directorio LDAP tal como la expone la organización (el "adaptado" del patrón Adapter):
 * no habla en usuario/contraseña sino en DN y códigos de resultado numéricos del protocolo LDAP.
 * El sistema no la usa directamente: {@link AdaptadorServicioAutenticacionLDAP} la traduce al
 * contrato {@link ServicioAutenticacionLDAP} que sí conocen los gestores.
 */
public interface DirectorioLdap {

    /** Resultado LDAP 0: el bind fue aceptado. */
    int RESULTADO_OK = 0;
    /** Resultado LDAP 49: credenciales inválidas. */
    int RESULTADO_CREDENCIALES_INVALIDAS = 49;

    /**
     * Intenta autenticarse contra el directorio (operación bind de LDAP).
     *
     * @param dn    nombre distinguido de la entrada, por ejemplo {@code uid=CONSULTOR,ou=consultores,dc=capitalhumano}
     * @param clave contraseña de la entrada
     * @return {@link #RESULTADO_OK} si se acepta; otro código de resultado LDAP en caso contrario
     */
    int bind(String dn, String clave);
}

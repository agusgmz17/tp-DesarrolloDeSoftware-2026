package grupo25.impltp.servicios;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdaptadorServicioAutenticacionLDAPTest {

    private static final String DN_CONSULTOR = "uid=CONSULTOR,ou=consultores,dc=capitalhumano";

    @Mock
    private DirectorioLdap directorio;

    @InjectMocks
    private AdaptadorServicioAutenticacionLDAP adaptador;

    @Test
    void traduceUsuarioYContraseniaAUnDnYAceptaElResultadoOk() {
        when(directorio.bind(DN_CONSULTOR, "1234")).thenReturn(DirectorioLdap.RESULTADO_OK);

        assertTrue(adaptador.autenticar("CONSULTOR", "1234"));
    }

    @Test
    void cualquierOtroCodigoDeResultadoSeTraduceAFalso() {
        when(directorio.bind(DN_CONSULTOR, "mala")).thenReturn(DirectorioLdap.RESULTADO_CREDENCIALES_INVALIDAS);

        assertFalse(adaptador.autenticar("CONSULTOR", "mala"));
    }

    @Test
    void sinUsuarioOContraseniaNoConsultaAlDirectorio() {
        assertFalse(adaptador.autenticar(null, "1234"));
        assertFalse(adaptador.autenticar("  ", "1234"));
        assertFalse(adaptador.autenticar("CONSULTOR", null));

        verifyNoInteractions(directorio);
    }

    @Test
    void unUsuarioConCaracteresDeDnNoLlegaAlDirectorio() {
        assertFalse(adaptador.autenticar("CONSULTOR,ou=admin", "1234"));

        verify(directorio, never()).bind(any(), any());
    }

    @Test
    void elDirectorioSimuladoSoloConoceAlConsultor() {
        DirectorioLdapSimulado simulado = new DirectorioLdapSimulado();

        assertEquals(DirectorioLdap.RESULTADO_OK, simulado.bind(DN_CONSULTOR, "1234"));
        assertEquals(DirectorioLdap.RESULTADO_CREDENCIALES_INVALIDAS, simulado.bind(DN_CONSULTOR, "otra"));
        assertEquals(DirectorioLdap.RESULTADO_CREDENCIALES_INVALIDAS, simulado.bind("uid=OTRO,ou=consultores,dc=capitalhumano", "1234"));
        assertEquals(DirectorioLdap.RESULTADO_CREDENCIALES_INVALIDAS, simulado.bind(null, "1234"));
        assertEquals(DirectorioLdap.RESULTADO_CREDENCIALES_INVALIDAS, simulado.bind("cn=CONSULTOR", "1234"));
    }

    @Test
    void integracionAdaptadorConDirectorioSimulado() {
        AdaptadorServicioAutenticacionLDAP real = new AdaptadorServicioAutenticacionLDAP(new DirectorioLdapSimulado());

        assertTrue(real.autenticar("CONSULTOR", "1234"));
        assertFalse(real.autenticar("CONSULTOR", "x"));
        assertFalse(real.autenticar("NADIE", "1234"));
    }
}

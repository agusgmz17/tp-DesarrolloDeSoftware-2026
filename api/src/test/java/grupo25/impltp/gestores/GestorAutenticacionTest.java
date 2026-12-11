package grupo25.impltp.gestores;

import grupo25.impltp.dao.UsuarioDAO;
import grupo25.impltp.servicios.ServicioAutenticacionLDAP;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorAutenticacionTest {

    @Mock
    private UsuarioDAO usuarioDAO;
    @Mock
    private ServicioAutenticacionLDAP ldap;

    private GestorAutenticacion gestor;

    @BeforeEach
    void setUp() {
        gestor = new GestorAutenticacion(usuarioDAO, ldap);
    }

    @Test
    void credencialesCorrectasAutentican() {
        when(usuarioDAO.existsById("CONSULTOR")).thenReturn(true);
        when(ldap.autenticar("CONSULTOR", "1234")).thenReturn(true);

        assertTrue(gestor.autenticarUsuario("CONSULTOR", "1234"));
    }

    @Test
    void elUsuarioSeNormalizaAMayusculasYSinEspaciosAntesDeConsultar() {
        when(usuarioDAO.existsById("CONSULTOR")).thenReturn(true);
        when(ldap.autenticar("CONSULTOR", "1234")).thenReturn(true);

        assertTrue(gestor.autenticarUsuario("  consultor ", "1234"));
        verify(ldap).autenticar("CONSULTOR", "1234");
    }

    @Test
    void contraseniaRechazadaPorElLdapNoAutentica() {
        when(usuarioDAO.existsById("CONSULTOR")).thenReturn(true);
        when(ldap.autenticar("CONSULTOR", "mala")).thenReturn(false);

        assertFalse(gestor.autenticarUsuario("CONSULTOR", "mala"));
    }

    @Test
    void ldapQueDevuelveNullSeTrataComoRechazo() {
        when(usuarioDAO.existsById("CONSULTOR")).thenReturn(true);
        when(ldap.autenticar("CONSULTOR", "1234")).thenReturn(null);

        assertFalse(gestor.autenticarUsuario("CONSULTOR", "1234"));
    }

    @Test
    void usuarioInexistenteNoAutenticaNiConsultaAlLdap() {
        when(usuarioDAO.existsById("FANTASMA")).thenReturn(false);

        assertFalse(gestor.autenticarUsuario("fantasma", "1234"));
        verify(ldap, never()).autenticar(anyString(), anyString());
    }

    @Test
    void datosVaciosONulosNoAutentican() {
        assertFalse(gestor.autenticarUsuario(null, "1234"));
        assertFalse(gestor.autenticarUsuario("  ", "1234"));
        assertFalse(gestor.autenticarUsuario("CONSULTOR", null));
        assertFalse(gestor.autenticarUsuario("CONSULTOR", " "));
        verifyNoInteractions(usuarioDAO, ldap);
    }

    @Test
    void superarLosMaximosDelLdapNoAutentica() {
        String usuarioLargo = "A".repeat(GestorAutenticacion.MAX_USUARIO + 1);
        String contraseniaLarga = "x".repeat(GestorAutenticacion.MAX_CONTRASENIA + 1);

        assertFalse(gestor.autenticarUsuario(usuarioLargo, "1234"));
        assertFalse(gestor.autenticarUsuario("CONSULTOR", contraseniaLarga));
        verifyNoInteractions(usuarioDAO, ldap);
    }

    @Test
    void enLosMaximosExactosSiSeConsulta() {
        String usuarioMaximo = "A".repeat(GestorAutenticacion.MAX_USUARIO);
        String contraseniaMaxima = "x".repeat(GestorAutenticacion.MAX_CONTRASENIA);
        when(usuarioDAO.existsById(usuarioMaximo)).thenReturn(true);
        when(ldap.autenticar(usuarioMaximo, contraseniaMaxima)).thenReturn(true);

        assertTrue(gestor.autenticarUsuario(usuarioMaximo, contraseniaMaxima));
    }

    @Test
    void normalizarUsuarioContemplaNull() {
        assertNull(GestorAutenticacion.normalizarUsuario(null));
        assertEquals("ABC", GestorAutenticacion.normalizarUsuario(" abc "));
    }
}

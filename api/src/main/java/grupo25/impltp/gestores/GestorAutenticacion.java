package grupo25.impltp.gestores;

import grupo25.impltp.dao.UsuarioDAO;
import grupo25.impltp.servicios.ServicioAutenticacionLDAP;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GestorAutenticacion {

    private final UsuarioDAO usuarioDAO;
    private final ServicioAutenticacionLDAP servicioAutenticacionLDAP;

    public GestorAutenticacion(UsuarioDAO usuarioDAO, ServicioAutenticacionLDAP servicioAutenticacionLDAP) {
        this.usuarioDAO = usuarioDAO;
        this.servicioAutenticacionLDAP = servicioAutenticacionLDAP;
    }

    @Transactional(readOnly = true)
    public Boolean autenticarUsuario(String usuario, String contrasenia) {
        if (usuario == null || usuario.isBlank() || contrasenia == null || contrasenia.isBlank()) {
            return false;
        }
        String nombreLimpio = usuario.trim();
        return usuarioDAO.existsById(nombreLimpio)
                && Boolean.TRUE.equals(servicioAutenticacionLDAP.autenticar(nombreLimpio, contrasenia));
    }
}

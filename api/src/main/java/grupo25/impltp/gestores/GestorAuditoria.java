package grupo25.impltp.gestores;

import grupo25.impltp.dao.AuditoriaDAO;
import grupo25.impltp.dao.UsuarioDAO;
import grupo25.impltp.entidades.RegistroAuditoria;
import grupo25.impltp.entidades.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class GestorAuditoria {

    private final AuditoriaDAO auditoriaDAO;
    private final UsuarioDAO usuarioDAO;

    public GestorAuditoria(AuditoriaDAO auditoriaDAO, UsuarioDAO usuarioDAO) {
        this.auditoriaDAO = auditoriaDAO;
        this.usuarioDAO = usuarioDAO;
    }

    @Transactional
    public void registrarOperacion(String nombreUsuario, String operacion, String entidad) {
        if (nombreUsuario == null || nombreUsuario.isBlank()) {
            throw new IllegalArgumentException("El usuario es obligatorio para registrar auditoría.");
        }

        String claveUsuario = nombreUsuario.trim();
        Usuario usuario = usuarioDAO.findById(claveUsuario).orElseGet(() -> {
            Usuario nuevo = new Usuario();
            nuevo.setNombreUsuario(claveUsuario);
            return usuarioDAO.save(nuevo);
        });

        RegistroAuditoria registro = new RegistroAuditoria();
        registro.setFechaHora(new Date());
        registro.setOperacionRealizada(operacion);
        registro.setEntidadAfectada(entidad);
        registro.setUsuario(usuario);
        auditoriaDAO.save(registro);
    }
}

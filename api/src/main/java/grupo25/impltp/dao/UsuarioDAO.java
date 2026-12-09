package grupo25.impltp.dao;

import grupo25.impltp.entidades.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioDAO extends JpaRepository<Usuario, String> {
}

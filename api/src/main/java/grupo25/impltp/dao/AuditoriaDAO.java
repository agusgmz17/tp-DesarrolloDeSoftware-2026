package grupo25.impltp.dao;

import grupo25.impltp.entidades.RegistroAuditoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditoriaDAO extends JpaRepository<RegistroAuditoria, Long> {
}

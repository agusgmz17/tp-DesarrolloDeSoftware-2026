package grupo25.impltp.dao;

import grupo25.impltp.entidades.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpresaDAO extends JpaRepository<Empresa, Long> {
}
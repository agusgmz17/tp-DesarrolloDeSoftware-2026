package grupo25.impltp.dao;

import grupo25.impltp.entidades.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmpresaDAO extends JpaRepository<Empresa, Long> {

    Optional<Empresa> findByRazonSocialIgnoreCase(String razonSocial);
}
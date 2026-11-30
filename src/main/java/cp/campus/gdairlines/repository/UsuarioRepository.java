package cp.campus.gdairlines.repository;

import cp.campus.gdairlines.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, String> {
}

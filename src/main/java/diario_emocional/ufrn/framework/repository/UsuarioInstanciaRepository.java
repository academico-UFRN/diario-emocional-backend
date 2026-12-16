package diario_emocional.ufrn.framework.repository;

import diario_emocional.ufrn.framework.entity.Usuario;
import diario_emocional.ufrn.framework.entity.UsuarioInstancia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioInstanciaRepository
        extends JpaRepository<UsuarioInstancia, Long> {

    Optional<UsuarioInstancia> findByUsuario(Usuario usuario);
}

package diario_emocional.ufrn.framework.repository;

import diario_emocional.ufrn.framework.entity.Avaliacao;
import diario_emocional.ufrn.framework.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@NoRepositoryBean
public interface AvaliacaoBaseRepository<T extends Avaliacao> extends JpaRepository<T, Long> {
    List<T> findByUsuario(Usuario usuario);

    Optional<T> findByIdAndUsuario(Long id, Usuario usuario);

    List<T> findAllByUsuario_IdAndDataRegistroBetween(Long usuarioId, LocalDate dataInicial, LocalDate dataFinal);

    List<T> findTop3ByUsuarioOrderByDataRegistroDescIdDesc(Usuario usuario);

    List<T> findTop7ByUsuarioOrderByDataRegistroDescIdDesc(Usuario usuario);
}

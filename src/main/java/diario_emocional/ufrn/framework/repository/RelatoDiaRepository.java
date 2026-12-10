package diario_emocional.ufrn.framework.repository;

import diario_emocional.ufrn.framework.entity.RelatoDia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RelatoDiaRepository extends JpaRepository<RelatoDia, Long> {

    boolean existsByUsuarioId(Long usuarioId);

    Optional<RelatoDia> findByIdAndUsuarioId(Long id, Long usuarioId);

    List<RelatoDia> findAllByUsuarioId(Long usuarioId);

    List<RelatoDia> findAllByUsuarioIdAndDataRegistroBetween(Long usuarioId, LocalDate inicio, LocalDate fim);
}

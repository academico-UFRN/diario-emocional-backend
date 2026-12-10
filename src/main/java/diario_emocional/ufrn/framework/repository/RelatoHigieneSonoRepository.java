package diario_emocional.ufrn.framework.repository;

import diario_emocional.ufrn.framework.entity.RelatoHigieneSono;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RelatoHigieneSonoRepository extends JpaRepository<RelatoHigieneSono, Long> {
    List<RelatoHigieneSono> findAllByUsuario_IdOrderByDataRegistroDescIdDesc(Long usuarioId);

    Optional<RelatoHigieneSono> findByIdAndUsuario_Id(Long id, Long usuarioId);

    List<RelatoHigieneSono> findAllByUsuario_IdAndDataRegistroBetween(Long usuarioId, LocalDate dataRegistroAntiga, LocalDate dataAtual);
}
package diario_emocional.ufrn.instancia_profissionais_saude.service;

import diario_emocional.ufrn.framework.exception.ResourceNotFoundException;
import diario_emocional.ufrn.framework.repository.AvaliacaoBaseRepository;
import diario_emocional.ufrn.framework.repository.UsuarioRepository;
import diario_emocional.ufrn.framework.service.AvaliacaoService;
import diario_emocional.ufrn.framework.service.StreakPeriodService;
import diario_emocional.ufrn.instancia_profissionais_saude.dto.AvaliacaoProfissionalSaudeRequestDTO;
import diario_emocional.ufrn.instancia_profissionais_saude.dto.AvaliacaoProfissionalSaudeResponseDTO;
import diario_emocional.ufrn.instancia_profissionais_saude.entity.AvaliacaoProfissionalSaude;
import diario_emocional.ufrn.instancia_profissionais_saude.repository.AvaliacaoProfissionalSaudeRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class AvaliacaoProfissionalSaudeService extends AvaliacaoService<
        AvaliacaoProfissionalSaude,
        AvaliacaoProfissionalSaudeRequestDTO,
        AvaliacaoProfissionalSaudeResponseDTO> {

    private final AvaliacaoProfissionalSaudeRepository avaliacaoProfissionalSaudeRepository;

    public AvaliacaoProfissionalSaudeService(
            AvaliacaoProfissionalSaudeRepository avaliacaoProfissionalSaudeRepository,
            UsuarioRepository usuarioRepository,
            StreakPeriodService streakPeriodService
    ) {
        super(usuarioRepository, streakPeriodService);
        this.avaliacaoProfissionalSaudeRepository = avaliacaoProfissionalSaudeRepository;
    }

    @Override
    protected AvaliacaoBaseRepository<AvaliacaoProfissionalSaude> getRepository() {
        return avaliacaoProfissionalSaudeRepository;
    }

    @Override
    protected AvaliacaoProfissionalSaudeResponseDTO convertToDTO(AvaliacaoProfissionalSaude entity) {
        return new AvaliacaoProfissionalSaudeResponseDTO(
                entity.getDataRegistro(),
                entity.getUsuario() != null ? entity.getUsuario().getId() : null,
                entity.getAvaliacaoDia(),
                entity.getTempoPlantaoHoras(),
                entity.getPacientesAtendidos(),
                entity.getNivelEstresse(),
                entity.getNivelSatisfacaoTrabalho(),
                entity.getTextoLivre()
        );
    }

    @Override
    protected AvaliacaoProfissionalSaude convertToEntity(AvaliacaoProfissionalSaudeRequestDTO dto) {
        return new AvaliacaoProfissionalSaude(
                dto.avaliacaoDia(),
                dto.textoLivre(),
                dto.tempoPlantaoHoras(),
                dto.pacientesAtendidos(),
                dto.nivelEstresse(),
                dto.nivelSatisfacaoTrabalho()
        );
    }

    @Override
    protected AvaliacaoProfissionalSaude atualizarCampos(
            AvaliacaoProfissionalSaude existente,
            AvaliacaoProfissionalSaude dadosNovos
    ) {
        existente.setAvaliacaoDia(dadosNovos.getAvaliacaoDia());
        existente.setTextoLivre(dadosNovos.getTextoLivre());
        existente.setTempoPlantaoHoras(dadosNovos.getTempoPlantaoHoras());
        existente.setPacientesAtendidos(dadosNovos.getPacientesAtendidos());
        existente.setNivelEstresse(dadosNovos.getNivelEstresse());
        existente.setNivelSatisfacaoTrabalho(dadosNovos.getNivelSatisfacaoTrabalho());
        return existente;
    }

    @Override
    protected RuntimeException notFoundException(LocalDate dataRegistro) {
        return new ResourceNotFoundException(
                "Avaliação de profissional de saúde não encontrada com data: " + dataRegistro
        );
    }

    @Override
    protected void validarEspecifico(AvaliacaoProfissionalSaude entity) {
        if (entity.getTempoPlantaoHoras() == null
                || entity.getTempoPlantaoHoras() < 0
                || entity.getTempoPlantaoHoras() > 24) {
            throw new IllegalArgumentException("O tempo de plantão deve estar entre 0 e 24 horas.");
        }
        if (entity.getPacientesAtendidos() == null || entity.getPacientesAtendidos() < 0) {
            throw new IllegalArgumentException("O número de pacientes atendidos deve ser maior ou igual a 0.");
        }
        if (entity.getNivelEstresse() == null
                || entity.getNivelEstresse() < 1
                || entity.getNivelEstresse() > 5) {
            throw new IllegalArgumentException("O nível de estresse deve ser uma nota de 1 a 5.");
        }
        if (entity.getNivelSatisfacaoTrabalho() == null
                || entity.getNivelSatisfacaoTrabalho() < 1
                || entity.getNivelSatisfacaoTrabalho() > 5) {
            throw new IllegalArgumentException("O nível de satisfação com o trabalho deve ser uma nota de 1 a 5.");
        }
    }
}

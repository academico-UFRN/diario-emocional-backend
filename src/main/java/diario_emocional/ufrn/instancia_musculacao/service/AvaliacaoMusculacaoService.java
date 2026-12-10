package diario_emocional.ufrn.instancia_musculacao.service;

import diario_emocional.ufrn.framework.exception.ResourceNotFoundException;
import diario_emocional.ufrn.framework.repository.AvaliacaoBaseRepository;
import diario_emocional.ufrn.framework.repository.UsuarioRepository;
import diario_emocional.ufrn.framework.service.AvaliacaoService;
import diario_emocional.ufrn.framework.service.StreakPeriodService;
import diario_emocional.ufrn.instancia_musculacao.dto.AvaliacaoMusculacaoRequestDTO;
import diario_emocional.ufrn.instancia_musculacao.dto.AvaliacaoMusculacaoResponseDTO;
import diario_emocional.ufrn.instancia_musculacao.entity.AvaliacaoMusculacao;
import diario_emocional.ufrn.instancia_musculacao.repository.AvaliacaoMusculacaoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AvaliacaoMusculacaoService extends AvaliacaoService<
        AvaliacaoMusculacao,
        AvaliacaoMusculacaoRequestDTO,
        AvaliacaoMusculacaoResponseDTO> {

    private final AvaliacaoMusculacaoRepository avaliacaoMusculacaoRepository;

    public AvaliacaoMusculacaoService(
            AvaliacaoMusculacaoRepository avaliacaoMusculacaoRepository,
            UsuarioRepository usuarioRepository,
            StreakPeriodService streakPeriodService
    ) {
        super(usuarioRepository, streakPeriodService);
        this.avaliacaoMusculacaoRepository = avaliacaoMusculacaoRepository;
    }

    @Override
    protected AvaliacaoBaseRepository<AvaliacaoMusculacao> getRepository() {
        return avaliacaoMusculacaoRepository;
    }

    @Override
    protected AvaliacaoMusculacaoResponseDTO convertToDTO(AvaliacaoMusculacao entity) {
        return new AvaliacaoMusculacaoResponseDTO(
                entity.getDataRegistro(),
                entity.getUsuario() != null ? entity.getUsuario().getId() : null,
                entity.getAvaliacaoDia(),
                entity.getTempoTreinoMinutos(),
                entity.getIntensidadeTreino(),
                List.copyOf(entity.getMotivadores()),
                entity.getDisposicaoPosTreino(),
                entity.getQualidadeAlimentacao(),
                entity.getTextoLivre()
        );
    }

    @Override
    protected AvaliacaoMusculacao convertToEntity(AvaliacaoMusculacaoRequestDTO dto) {
        return new AvaliacaoMusculacao(
                dto.avaliacaoDia(),
                dto.textoLivre(),
                dto.tempoTreinoMinutos(),
                dto.intensidadeTreino(),
                dto.motivadores(),
                dto.disposicaoPosTreino(),
                dto.qualidadeAlimentacao()
        );
    }

    @Override
    protected AvaliacaoMusculacao atualizarCampos(
            AvaliacaoMusculacao existente,
            AvaliacaoMusculacao dadosNovos
    ) {
        existente.setAvaliacaoDia(dadosNovos.getAvaliacaoDia());
        existente.setTextoLivre(dadosNovos.getTextoLivre());
        existente.setTempoTreinoMinutos(dadosNovos.getTempoTreinoMinutos());
        existente.setIntensidadeTreino(dadosNovos.getIntensidadeTreino());
        existente.setMotivadores(dadosNovos.getMotivadores());
        existente.setDisposicaoPosTreino(dadosNovos.getDisposicaoPosTreino());
        existente.setQualidadeAlimentacao(dadosNovos.getQualidadeAlimentacao());
        return existente;
    }

    @Override
    protected RuntimeException notFoundException(LocalDate dataRegistro) {
        return new ResourceNotFoundException(
                "Avaliação de musculação não encontrada com data: " + dataRegistro
        );
    }

    @Override
    protected void validarEspecifico(AvaliacaoMusculacao entity) {
        if (entity.getTempoTreinoMinutos() == null
                || entity.getTempoTreinoMinutos() < 0
                || entity.getTempoTreinoMinutos() > 1440) {
            throw new IllegalArgumentException("O tempo de treino em minutos deve estar entre 0 e 1440.");
        }
        if (entity.getIntensidadeTreino() == null) {
            throw new IllegalArgumentException("A intensidade do treino é obrigatória.");
        }
        if (entity.getMotivadores() != null
                && entity.getMotivadores().stream().anyMatch(m -> m == null || m.isBlank())) {
            throw new IllegalArgumentException("Os motivadores não podem conter valores nulos ou vazios.");
        }
        if (entity.getDisposicaoPosTreino() == null
                || entity.getDisposicaoPosTreino() < 1
                || entity.getDisposicaoPosTreino() > 5) {
            throw new IllegalArgumentException("A disposição pós-treino deve ser uma nota de 1 a 5.");
        }
        if (entity.getQualidadeAlimentacao() == null
                || entity.getQualidadeAlimentacao() < 1
                || entity.getQualidadeAlimentacao() > 5) {
            throw new IllegalArgumentException("A qualidade da alimentação deve ser uma nota de 1 a 5.");
        }
    }
}

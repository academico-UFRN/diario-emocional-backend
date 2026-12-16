package diario_emocional.ufrn.framework.service;

import diario_emocional.ufrn.framework.entity.Avaliacao;
import diario_emocional.ufrn.framework.entity.Usuario;
import diario_emocional.ufrn.framework.enums.Instancia;
import diario_emocional.ufrn.instancia_estudantes.repository.AvaliacaoEstudanteRepository;
import diario_emocional.ufrn.instancia_musculacao.repository.AvaliacaoMusculacaoRepository;
import diario_emocional.ufrn.instancia_profissionais_saude.repository.AvaliacaoProfissionalSaudeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AvaliacaoContextoService {

    private final AvaliacaoEstudanteRepository avaliacaoEstudanteRepository;
    private final AvaliacaoMusculacaoRepository avaliacaoMusculacaoRepository;
    private final AvaliacaoProfissionalSaudeRepository avaliacaoProfissionalSaudeRepository;

    public AvaliacaoContextoService(
            AvaliacaoEstudanteRepository avaliacaoEstudanteRepository,
            AvaliacaoMusculacaoRepository avaliacaoMusculacaoRepository,
            AvaliacaoProfissionalSaudeRepository avaliacaoProfissionalSaudeRepository
    ) {
        this.avaliacaoEstudanteRepository = avaliacaoEstudanteRepository;
        this.avaliacaoMusculacaoRepository = avaliacaoMusculacaoRepository;
        this.avaliacaoProfissionalSaudeRepository = avaliacaoProfissionalSaudeRepository;
    }

    public List<Avaliacao> buscarRecentes(Usuario usuario, Instancia instancia) {
        if (usuario == null) {
            throw new IllegalArgumentException("O usuário deve ser informado.");
        }
        if (instancia == null) {
            throw new IllegalArgumentException("A instância deve ser informada.");
        }

        return switch (instancia) {
            case ESTUDANTE -> paraAvaliacoes(
                    avaliacaoEstudanteRepository
                            .findTop7ByUsuarioOrderByDataRegistroDescIdDesc(usuario)
            );
            case MUSCULACAO -> paraAvaliacoes(
                    avaliacaoMusculacaoRepository
                            .findTop7ByUsuarioOrderByDataRegistroDescIdDesc(usuario)
            );
            case PROFISSIONAL_SAUDE -> paraAvaliacoes(
                    avaliacaoProfissionalSaudeRepository
                            .findTop7ByUsuarioOrderByDataRegistroDescIdDesc(usuario)
            );
        };
    }

    private <T extends Avaliacao> List<Avaliacao> paraAvaliacoes(List<T> avaliacoes) {
        return avaliacoes.stream()
                .map(Avaliacao.class::cast)
                .toList();
    }
}

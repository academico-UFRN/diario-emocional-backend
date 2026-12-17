package diario_emocional.ufrn.instancia_profissionais_saude.service;

import diario_emocional.ufrn.framework.entity.Avaliacao;
import diario_emocional.ufrn.framework.entity.MensagensContexto;
import diario_emocional.ufrn.framework.prompts.PromptTemplate;
import diario_emocional.ufrn.framework.repository.AtividadeObrigatoriaRepository;
import diario_emocional.ufrn.framework.repository.RelatoDiaRepository;
import diario_emocional.ufrn.framework.repository.RelatoHigieneSonoRepository;
import diario_emocional.ufrn.framework.repository.SolicitacaoRepository;
import diario_emocional.ufrn.framework.repository.UsuarioRepository;
import diario_emocional.ufrn.framework.service.IAService;
import diario_emocional.ufrn.framework.service.SugestaoService;
import diario_emocional.ufrn.framework.strategy.AnaliseContextoStrategy;
import diario_emocional.ufrn.instancia_profissionais_saude.prompts.SugestoesProfissionalSaudePromptTemplate;
import diario_emocional.ufrn.instancia_profissionais_saude.repository.AvaliacaoProfissionalSaudeRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

@Service
public class SugestoesProfissionalSaudeService extends SugestaoService {

    private final AvaliacaoProfissionalSaudeRepository avaliacaoProfissionalSaudeRepository;

    public SugestoesProfissionalSaudeService(
            IAService iaService,
            ObjectMapper objectMapper,
            SolicitacaoRepository solicitacaoRepository,
            UsuarioRepository usuarioRepository,
            RelatoDiaRepository relatoDiaRepository,
            RelatoHigieneSonoRepository relatoHigieneSonoRepository,
            AtividadeObrigatoriaRepository atividadeObrigatoriaRepository,
            @Qualifier("analiseProfissionalSaudeStrategy")
            AnaliseContextoStrategy analiseContextoStrategy,
            AvaliacaoProfissionalSaudeRepository avaliacaoProfissionalSaudeRepository
    ) {
        super(
                iaService,
                objectMapper,
                solicitacaoRepository,
                usuarioRepository,
                relatoDiaRepository,
                relatoHigieneSonoRepository,
                atividadeObrigatoriaRepository,
                analiseContextoStrategy,
                new MensagensContexto(
                        "Não existe nenhum relato do dia do profissional da saúde nos últimos 7 dias.",
                        "Não existe nenhum relato de higiene do sono do profissional da saúde nos últimos 7 dias.",
                        "Não existe nenhuma atividade obrigatória cadastrada para o profissional da saúde.",
                        "Não existe nenhuma avaliação de sentimentos do profissional da saúde nos últimos 7 dias."
                )
        );
        this.avaliacaoProfissionalSaudeRepository =
                avaliacaoProfissionalSaudeRepository;
    }

    @Override
    protected List<? extends Avaliacao> buscarAvaliacoes(
            Long usuarioId,
            LocalDate dataInicial,
            LocalDate dataFinal
    ) {
        return avaliacaoProfissionalSaudeRepository
                .findAllByUsuario_IdAndDataRegistroBetween(
                        usuarioId, dataInicial, dataFinal);
    }

    @Override
    protected PromptTemplate criarTemplate(String contextoAnalisado) {
        return new SugestoesProfissionalSaudePromptTemplate(contextoAnalisado);
    }
}

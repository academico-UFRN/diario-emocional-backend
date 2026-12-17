package diario_emocional.ufrn.instancia_musculacao.service;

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
import diario_emocional.ufrn.instancia_musculacao.prompts.SugestoesMusculacaoPromptTemplate;
import diario_emocional.ufrn.instancia_musculacao.repository.AvaliacaoMusculacaoRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

@Service
public class SugestoesMusculacaoService extends SugestaoService {

    private final AvaliacaoMusculacaoRepository avaliacaoMusculacaoRepository;

    public SugestoesMusculacaoService(
            IAService iaService,
            ObjectMapper objectMapper,
            SolicitacaoRepository solicitacaoRepository,
            UsuarioRepository usuarioRepository,
            RelatoDiaRepository relatoDiaRepository,
            RelatoHigieneSonoRepository relatoHigieneSonoRepository,
            AtividadeObrigatoriaRepository atividadeObrigatoriaRepository,
            @Qualifier("analiseMusculacaoStrategy")
            AnaliseContextoStrategy analiseContextoStrategy,
            AvaliacaoMusculacaoRepository avaliacaoMusculacaoRepository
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
                        "Não existe nenhum relato do dia de musculacao nos últimos 7 dias.",
                        "Não existe nenhum relato de higiene do sono nde musculacao nos últimos 7 dias.",
                        "Não existe nenhuma atividade obrigatória de musculacao cadastrada.",
                        "Não existe nenhuma avaliação de sentimentos de musculacao nos últimos 7 dias."
                )
        );
        this.avaliacaoMusculacaoRepository = avaliacaoMusculacaoRepository;
    }

    @Override
    protected List<? extends Avaliacao> buscarAvaliacoes(
            Long usuarioId,
            LocalDate dataInicial,
            LocalDate dataFinal
    ) {
        return avaliacaoMusculacaoRepository
                .findAllByUsuario_IdAndDataRegistroBetween(
                        usuarioId, dataInicial, dataFinal);
    }

    @Override
    protected PromptTemplate criarTemplate(String contextoAnalisado) {
        return new SugestoesMusculacaoPromptTemplate(contextoAnalisado);
    }
}

package diario_emocional.ufrn.instancia_estudantes.service;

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
import diario_emocional.ufrn.instancia_estudantes.prompts.SugestoesEstudantePromptTemplate;
import diario_emocional.ufrn.instancia_estudantes.repository.AvaliacaoEstudanteRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

@Service
public class SugestoesEstudanteService extends SugestaoService {

    private final AvaliacaoEstudanteRepository avaliacaoEstudanteRepository;

    public SugestoesEstudanteService(
            IAService iaService,
            ObjectMapper objectMapper,
            SolicitacaoRepository solicitacaoRepository,
            UsuarioRepository usuarioRepository,
            RelatoDiaRepository relatoDiaRepository,
            RelatoHigieneSonoRepository relatoHigieneSonoRepository,
            AtividadeObrigatoriaRepository atividadeObrigatoriaRepository,
            AvaliacaoEstudanteRepository avaliacaoEstudanteRepository,
            @Qualifier("analiseEstudanteStrategy")
            AnaliseContextoStrategy analiseContextoStrategy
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
                        "Não existe nenhum relato do dia nos últimos 7 dias.",
                        "Não existe nenhum relato de higiene do sono do estudante nos últimos 7 dias.",
                        "Não existe nenhuma atividade obrigatória do estudante cadastrada.",
                        "Não existe nenhuma avaliação de sentimentos do estudante nos últimos 7 dias."
                )
        );
        this.avaliacaoEstudanteRepository = avaliacaoEstudanteRepository;
    }

    @Override
    protected List<? extends Avaliacao> buscarAvaliacoes(
            Long usuarioId,
            LocalDate dataInicial,
            LocalDate dataFinal
    ) {
        return avaliacaoEstudanteRepository
                .findAllByUsuario_IdAndDataRegistroBetween(
                        usuarioId, dataInicial, dataFinal);
    }

    @Override
    protected PromptTemplate criarTemplate(String contextoAnalisado) {
        return new SugestoesEstudantePromptTemplate(contextoAnalisado);
    }
}

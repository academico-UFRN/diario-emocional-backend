package diario_emocional.ufrn.instancia_musculacao.service;

import diario_emocional.ufrn.framework.entity.AtividadeObrigatoria;
import diario_emocional.ufrn.framework.entity.Avaliacao;
import diario_emocional.ufrn.framework.entity.RelatoDia;
import diario_emocional.ufrn.framework.entity.RelatoHigieneSono;
import diario_emocional.ufrn.framework.exception.ResourceNotFoundException;
import diario_emocional.ufrn.framework.prompts.PromptTemplate;
import diario_emocional.ufrn.framework.repository.AtividadeObrigatoriaRepository;
import diario_emocional.ufrn.framework.repository.RelatoDiaRepository;
import diario_emocional.ufrn.framework.repository.RelatoHigieneSonoRepository;
import diario_emocional.ufrn.framework.repository.SolicitacaoRepository;
import diario_emocional.ufrn.framework.repository.UsuarioRepository;
import diario_emocional.ufrn.framework.service.IAService;
import diario_emocional.ufrn.framework.service.SugestaoService;
import diario_emocional.ufrn.framework.strategy.AnaliseContextoStrategy;
import diario_emocional.ufrn.instancia_estudantes.entity.AvaliacaoEstudante;
import diario_emocional.ufrn.instancia_estudantes.repository.AvaliacaoEstudanteRepository;
import diario_emocional.ufrn.instancia_musculacao.entity.AvaliacaoMusculacao;
import diario_emocional.ufrn.instancia_musculacao.repository.AvaliacaoMusculacaoRepository;
import diario_emocional.ufrn.instancia_musculacao.prompts.SugestoesMusculacaoPromptTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class SugestoesMusculacaoService extends SugestaoService {

    private final RelatoDiaRepository relatoDiaRepository;
    private final RelatoHigieneSonoRepository relatoHigieneSonoRepository;
    private final AtividadeObrigatoriaRepository atividadeObrigatoriaRepository;
    private final AnaliseContextoStrategy analiseContextoStrategy;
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
        super(iaService, objectMapper, solicitacaoRepository, usuarioRepository);
        this.relatoDiaRepository = relatoDiaRepository;
        this.relatoHigieneSonoRepository = relatoHigieneSonoRepository;
        this.atividadeObrigatoriaRepository = atividadeObrigatoriaRepository;
        this.analiseContextoStrategy = analiseContextoStrategy;
        this.avaliacaoMusculacaoRepository = avaliacaoMusculacaoRepository;
    }

    @Override
    protected String criarPromptComContexto(Long usuarioId, LocalDate data) {
        LocalDate dataInicial = data.minusDays(6);

        List<RelatoDia> relatos =
                relatoDiaRepository.findAllByUsuarioIdAndDataRegistroBetween(
                        usuarioId, dataInicial, data);
        List<RelatoHigieneSono> relatosSono =
                relatoHigieneSonoRepository
                        .findAllByUsuario_IdAndDataRegistroBetween(
                                usuarioId, dataInicial, data);
        List<AtividadeObrigatoria> atividades =
                atividadeObrigatoriaRepository
                        .findAllByUsuario_IdAndAtivoTrue(usuarioId);

        List<AvaliacaoMusculacao> avaliacoes =
                avaliacaoMusculacaoRepository
                        .findAllByUsuario_IdAndDataRegistroBetween(
                                usuarioId,
                                dataInicial,
                                data
                        );

        validarContexto(
                relatos,
                relatosSono,
                atividades,
                avaliacoes
        );

        String contextoAnalisado = analiseContextoStrategy.analisar(
                atividades, relatos, relatosSono, avaliacoes, data);
        PromptTemplate template =
                new SugestoesMusculacaoPromptTemplate(contextoAnalisado);
        return template.montarPrompt();
    }

    private void validarContexto(
            List<RelatoDia> relatos,
            List<RelatoHigieneSono> relatosSono,
            List<AtividadeObrigatoria> atividades,
            List<AvaliacaoMusculacao> avaliacaoMusculacaos
    ) {
        List<String> erros = new ArrayList<>();

        if (relatos.isEmpty()) {
            erros.add("Não existe nenhum relato do dia de musculacao nos últimos 7 dias.");
        }
        if (relatosSono.isEmpty()) {
            erros.add(
                    "Não existe nenhum relato de higiene do sono nde musculacao nos últimos 7 dias.");
        }
        if (atividades.isEmpty()) {
            erros.add("Não existe nenhuma atividade obrigatória de musculacao cadastrada.");
        }
        if(avaliacaoMusculacaos.isEmpty()){
            erros.add("Não existe nenhuma avaliação de sentimentos de musculacao nos últimos 7 dias.");
        }

        if (!erros.isEmpty()) {
            throw new ResourceNotFoundException(String.join(" ", erros));
        }
    }
}
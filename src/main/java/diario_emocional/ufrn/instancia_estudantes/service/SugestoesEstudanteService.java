package diario_emocional.ufrn.instancia_estudantes.service;

import diario_emocional.ufrn.framework.entity.AtividadeObrigatoria;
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
import diario_emocional.ufrn.instancia_estudantes.prompts.SugestoesEstudantePromptTemplate;
import diario_emocional.ufrn.instancia_estudantes.repository.AvaliacaoEstudanteRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class SugestoesEstudanteService extends SugestaoService {

    private final RelatoDiaRepository relatoDiaRepository;
    private final RelatoHigieneSonoRepository relatoHigieneSonoRepository;
    private final AtividadeObrigatoriaRepository atividadeObrigatoriaRepository;
    private final AvaliacaoEstudanteRepository avaliacaoEstudanteRepository;
    private final AnaliseContextoStrategy analiseContextoStrategy;
    private final ObjectMapper objectMapper;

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
                usuarioRepository
        );

        this.relatoDiaRepository = relatoDiaRepository;
        this.relatoHigieneSonoRepository = relatoHigieneSonoRepository;
        this.atividadeObrigatoriaRepository = atividadeObrigatoriaRepository;
        this.avaliacaoEstudanteRepository = avaliacaoEstudanteRepository;
        this.analiseContextoStrategy = analiseContextoStrategy;
        this.objectMapper = objectMapper;
    }

    @Override
    protected String criarPromptComContexto(
            Long usuarioId,
            LocalDate data
    ) {
        LocalDate dataInicial = data.minusDays(6);

        List<RelatoDia> relatos =
                relatoDiaRepository
                        .findAllByUsuarioIdAndDataRegistroBetween(
                                usuarioId,
                                dataInicial,
                                data
                        );

        List<RelatoHigieneSono> relatosSono =
                relatoHigieneSonoRepository
                        .findAllByUsuario_IdAndDataRegistroBetween(
                                usuarioId,
                                dataInicial,
                                data
                        );

        List<AtividadeObrigatoria> atividades =
                atividadeObrigatoriaRepository
                        .findAllByUsuario_IdAndAtivoTrue(usuarioId);

        List<AvaliacaoEstudante> avaliacoes =
                avaliacaoEstudanteRepository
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

        // Aplica as regras específicas do contexto acadêmico.
        String contextoAnalisado = analiseContextoStrategy.analisar(
                atividades,
                relatos,
                relatosSono,
                avaliacoes,
                data
        );

        // Monta o prompt usando o resultado da estratégia.
        PromptTemplate template = new SugestoesEstudantePromptTemplate(
                contextoAnalisado);

        System.out.println("Contexto analisado: " + contextoAnalisado);

        return template.montarPrompt();
    }

    private void validarContexto(
            List<RelatoDia> relatos,
            List<RelatoHigieneSono> relatosSono,
            List<AtividadeObrigatoria> atividades,
            List<AvaliacaoEstudante> avaliacoes
    ) {
        List<String> erros = new ArrayList<>();

        if (relatos.isEmpty()) {
            erros.add(
                    "Não existe nenhum relato do dia nos últimos 7 dias."
            );
        }

        if (relatosSono.isEmpty()) {
            erros.add(
                    "Não existe nenhum relato de higiene do sono do estudante nos últimos 7 dias."
            );
        }

        if (atividades.isEmpty()) {
            erros.add(
                    "Não existe nenhuma atividade obrigatória do estudante cadastrada."
            );
        }

        if (avaliacoes.isEmpty()) {
            erros.add(
                    "Não existe nenhuma avaliação de sentimentos do estudante nos últimos 7 dias."
            );
        }

        if (!erros.isEmpty()) {
            throw new ResourceNotFoundException(
                    String.join(" ", erros)
            );
        }
    }
}
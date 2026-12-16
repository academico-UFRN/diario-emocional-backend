package diario_emocional.ufrn.instancia_profissionais_saude.service;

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
import diario_emocional.ufrn.instancia_profissionais_saude.entity.AvaliacaoProfissionalSaude;
import diario_emocional.ufrn.instancia_profissionais_saude.repository.AvaliacaoProfissionalSaudeRepository;
import diario_emocional.ufrn.instancia_profissionais_saude.prompts.SugestoesProfissionalSaudePromptTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class SugestoesProfissionalSaudeService extends SugestaoService {

    private final RelatoDiaRepository relatoDiaRepository;
    private final RelatoHigieneSonoRepository relatoHigieneSonoRepository;
    private final AtividadeObrigatoriaRepository atividadeObrigatoriaRepository;
    private final AnaliseContextoStrategy analiseContextoStrategy;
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
        super(iaService, objectMapper, solicitacaoRepository, usuarioRepository);
        this.relatoDiaRepository = relatoDiaRepository;
        this.relatoHigieneSonoRepository = relatoHigieneSonoRepository;
        this.atividadeObrigatoriaRepository = atividadeObrigatoriaRepository;
        this.analiseContextoStrategy = analiseContextoStrategy;
        this.avaliacaoProfissionalSaudeRepository = avaliacaoProfissionalSaudeRepository;
    }

    @Override
    protected String criarPromptComContexto(Long usuarioId, LocalDate data) {
        LocalDate dataInicial = data.minusDays(6);

        List<RelatoDia> relatos =
                relatoDiaRepository.findAllByUsuarioIdAndDataRegistroBetween(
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

        List<AvaliacaoProfissionalSaude> avaliacoes =
                avaliacaoProfissionalSaudeRepository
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
                atividades,
                relatos,
                relatosSono,
                avaliacoes,
                data
        );

        PromptTemplate template =
                new SugestoesProfissionalSaudePromptTemplate(contextoAnalisado);

        return template.montarPrompt();
    }

    private void validarContexto(
            List<RelatoDia> relatos,
            List<RelatoHigieneSono> relatosSono,
            List<AtividadeObrigatoria> atividades,
            List<AvaliacaoProfissionalSaude> avaliacoes
    ) {
        List<String> erros = new ArrayList<>();

        if (relatos.isEmpty()) {
            erros.add(
                    "Não existe nenhum relato do dia do profissional da saúde nos últimos 7 dias."
            );
        }

        if (relatosSono.isEmpty()) {
            erros.add(
                    "Não existe nenhum relato de higiene do sono do profissional da saúde nos últimos 7 dias."
            );
        }

        if (atividades.isEmpty()) {
            erros.add(
                    "Não existe nenhuma atividade obrigatória cadastrada para o profissional da saúde."
            );
        }

        if (avaliacoes.isEmpty()) {
            erros.add(
                    "Não existe nenhuma avaliação de sentimentos do profissional da saúde nos últimos 7 dias."
            );
        }

        if (!erros.isEmpty()) {
            throw new ResourceNotFoundException(String.join(" ", erros));
        }
    }
}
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
import diario_emocional.ufrn.instancia_musculacao.strategy.AnaliseMusculacaoStrategy;
import diario_emocional.ufrn.instancia_musculacao.prompts.SugestoesMusculacaoPromptTemplate;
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
    private final AnaliseMusculacaoStrategy analiseMusculacaoStrategy;

    public SugestoesMusculacaoService(
            IAService iaService,
            ObjectMapper objectMapper,
            SolicitacaoRepository solicitacaoRepository,
            UsuarioRepository usuarioRepository,
            RelatoDiaRepository relatoDiaRepository,
            RelatoHigieneSonoRepository relatoHigieneSonoRepository,
            AtividadeObrigatoriaRepository atividadeObrigatoriaRepository,
            AnaliseMusculacaoStrategy analiseMusculacaoStrategy
    ) {
        super(iaService, objectMapper, solicitacaoRepository, usuarioRepository);
        this.relatoDiaRepository = relatoDiaRepository;
        this.relatoHigieneSonoRepository = relatoHigieneSonoRepository;
        this.atividadeObrigatoriaRepository = atividadeObrigatoriaRepository;
        this.analiseMusculacaoStrategy = analiseMusculacaoStrategy;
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

        validarContexto(relatos, relatosSono, atividades);

        // Esta instância ainda não possui avaliação própria; a estratégia atual não a
        // utiliza.
        List<Avaliacao> avaliacoes = List.of();
        String contextoAnalisado = analiseMusculacaoStrategy.analisar(
                atividades, relatos, relatosSono, avaliacoes, data);
        PromptTemplate template =
                new SugestoesMusculacaoPromptTemplate(contextoAnalisado);
        return template.montarPrompt();
    }

    private void validarContexto(
            List<RelatoDia> relatos,
            List<RelatoHigieneSono> relatosSono,
            List<AtividadeObrigatoria> atividades
    ) {
        List<String> erros = new ArrayList<>();

        if (relatos.isEmpty()) {
            erros.add("Não existe nenhum relato do dia nos últimos 7 dias.");
        }
        if (relatosSono.isEmpty()) {
            erros.add(
                    "Não existe nenhum relato de higiene do sono nos últimos 7 dias.");
        }
        if (atividades.isEmpty()) {
            erros.add("Não existe nenhuma atividade obrigatória cadastrada.");
        }
        if (!erros.isEmpty()) {
            throw new ResourceNotFoundException(String.join(" ", erros));
        }
    }
}

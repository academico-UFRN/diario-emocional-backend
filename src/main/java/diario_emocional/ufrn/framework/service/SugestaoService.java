package diario_emocional.ufrn.framework.service;

import diario_emocional.ufrn.framework.dto.RespostasSugestaoDTO;
import diario_emocional.ufrn.framework.dto.SugestaoDTO;
import diario_emocional.ufrn.framework.dto.IA.GeminiResponseDTO;
import diario_emocional.ufrn.framework.entity.AtividadeObrigatoria;
import diario_emocional.ufrn.framework.entity.Avaliacao;
import diario_emocional.ufrn.framework.entity.MensagensContexto;
import diario_emocional.ufrn.framework.entity.RelatoDia;
import diario_emocional.ufrn.framework.entity.RelatoHigieneSono;
import diario_emocional.ufrn.framework.entity.Solicitacao;
import diario_emocional.ufrn.framework.entity.Sugestao;
import diario_emocional.ufrn.framework.entity.Usuario;
import diario_emocional.ufrn.framework.exception.ResourceNotFoundException;
import diario_emocional.ufrn.framework.prompts.PromptTemplate;
import diario_emocional.ufrn.framework.repository.AtividadeObrigatoriaRepository;
import diario_emocional.ufrn.framework.repository.RelatoDiaRepository;
import diario_emocional.ufrn.framework.repository.RelatoHigieneSonoRepository;
import diario_emocional.ufrn.framework.repository.SolicitacaoRepository;
import diario_emocional.ufrn.framework.repository.UsuarioRepository;
import diario_emocional.ufrn.framework.strategy.AnaliseContextoStrategy;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public abstract class SugestaoService {

    protected final IAService iaService;
    protected final ObjectMapper objectMapper;

    private final SolicitacaoRepository solicitacaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final RelatoDiaRepository relatoDiaRepository;
    private final RelatoHigieneSonoRepository relatoHigieneSonoRepository;
    private final AtividadeObrigatoriaRepository atividadeObrigatoriaRepository;
    private final AnaliseContextoStrategy analiseContextoStrategy;
    private final MensagensContexto mensagensContexto;

    protected SugestaoService(
            IAService iaService,
            ObjectMapper objectMapper,
            SolicitacaoRepository solicitacaoRepository,
            UsuarioRepository usuarioRepository,
            RelatoDiaRepository relatoDiaRepository,
            RelatoHigieneSonoRepository relatoHigieneSonoRepository,
            AtividadeObrigatoriaRepository atividadeObrigatoriaRepository,
            AnaliseContextoStrategy analiseContextoStrategy,
            MensagensContexto mensagensContexto
    ) {
        this.iaService = iaService;
        this.objectMapper = objectMapper;
        this.solicitacaoRepository = solicitacaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.relatoDiaRepository = relatoDiaRepository;
        this.relatoHigieneSonoRepository = relatoHigieneSonoRepository;
        this.atividadeObrigatoriaRepository = atividadeObrigatoriaRepository;
        this.analiseContextoStrategy = analiseContextoStrategy;
        this.mensagensContexto = mensagensContexto;
    }

    protected abstract List<? extends Avaliacao> buscarAvaliacoes(
            Long usuarioId,
            LocalDate dataInicial,
            LocalDate dataFinal
    );

    protected abstract PromptTemplate criarTemplate(String contextoAnalisado);

    protected final String criarPromptComContexto(Long usuarioId, LocalDate data) {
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
        List<? extends Avaliacao> avaliacoes =
                buscarAvaliacoes(usuarioId, dataInicial, data);

        validarContexto(relatos, relatosSono, atividades, avaliacoes);

        String contextoAnalisado = analiseContextoStrategy.analisar(
                atividades, relatos, relatosSono, avaliacoes, data);
        return criarTemplate(contextoAnalisado).montarPrompt();
    }

    private void validarContexto(
            List<RelatoDia> relatos,
            List<RelatoHigieneSono> relatosSono,
            List<AtividadeObrigatoria> atividades,
            List<? extends Avaliacao> avaliacoes
    ) {
        List<String> erros = new ArrayList<>();

        if (relatos.isEmpty()) {
            erros.add(mensagensContexto.relatoAusente());
        }
        if (relatosSono.isEmpty()) {
            erros.add(mensagensContexto.sonoAusente());
        }
        if (atividades.isEmpty()) {
            erros.add(mensagensContexto.atividadeAusente());
        }
        if (avaliacoes.isEmpty()) {
            erros.add(mensagensContexto.avaliacaoAusente());
        }

        if (!erros.isEmpty()) {
            throw new ResourceNotFoundException(String.join(" ", erros));
        }
    }

    protected final void validarSugestoes(List<SugestaoDTO> sugestoes) {
        if (sugestoes == null || sugestoes.size() != 3) {
            throw new IllegalStateException(
                    "A IA não retornou exatamente 3 sugestões."
            );
        }
    }

    public Solicitacao criarSolicitacao(Long usuarioId, LocalDate data)
            throws IOException, InterruptedException {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "O usuário responsável não existe."
                ));

        String prompt = criarPromptComContexto(usuarioId, data);
        GeminiResponseDTO respostaIA = iaService.retornarSugestoesSaudeMental(prompt);
        String respostaJson = iaService.retornarStringSugestao(respostaIA);
        RespostasSugestaoDTO resposta =
                objectMapper.readValue(respostaJson, RespostasSugestaoDTO.class);

        if (resposta == null || resposta.getSugestoes() == null) {
            throw new IllegalStateException(
                    "A IA não retornou uma lista válida de sugestões."
            );
        }

        List<SugestaoDTO> sugestoesDTO = resposta.getSugestoes();
        validarSugestoes(sugestoesDTO);

        Solicitacao solicitacao = new Solicitacao();
        solicitacao.setDataRegistro(data);
        solicitacao.setUsuario(usuario);

        List<Sugestao> sugestoes = new ArrayList<>();
        for (SugestaoDTO sugestaoDTO : sugestoesDTO) {
            Sugestao sugestao = new Sugestao(
                    sugestaoDTO.getAcao(),
                    sugestaoDTO.getMotivo()
            );
            sugestao.setSolicitacao(solicitacao);
            sugestoes.add(sugestao);
        }

        solicitacao.setSugestoes(sugestoes);
        return solicitacaoRepository.save(solicitacao);
    }

    public List<Solicitacao> buscarVariasSolicitacoes(Long usuarioId) {
        validarUsuario(usuarioId);
        return solicitacaoRepository
                .findAllByUsuario_IdOrderByDataRegistroDescIdDesc(usuarioId);
    }

    public Solicitacao buscarSolicitacaoEspecifica(Long usuarioId, Long solicitacaoId) {
        validarUsuario(usuarioId);

        if (!solicitacaoRepository.existsByUsuario_IdAndId(usuarioId, solicitacaoId)) {
            throw new ResourceNotFoundException(
                    "Não foi possível encontrar essa solicitação de saúde mental para esse usuário."
            );
        }

        return solicitacaoRepository.findByUsuario_IdAndId(usuarioId, solicitacaoId);
    }

    private void validarUsuario(Long usuarioId) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new ResourceNotFoundException(
                    "O usuário responsável não existe."
            );
        }
    }
}

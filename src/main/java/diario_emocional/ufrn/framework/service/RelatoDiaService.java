package diario_emocional.ufrn.framework.service;

import diario_emocional.ufrn.framework.dto.IA.GeminiResponseDTO;
import diario_emocional.ufrn.framework.dto.RelatoDiaEditarDto;
import diario_emocional.ufrn.framework.entity.RelatoDia;
import diario_emocional.ufrn.framework.entity.Usuario;
import diario_emocional.ufrn.framework.exception.ResourceNotFoundException;
import diario_emocional.ufrn.framework.repository.RelatoDiaRepository;
import diario_emocional.ufrn.framework.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class RelatoDiaService {
    private final RelatoDiaRepository relatoDiaRepository;
    private final UsuarioRepository usuarioRepository;
    private final StreakPeriodService streakPeriodService;
    private final IAService iaService;

    public RelatoDiaService(RelatoDiaRepository relatoDiaRepository, UsuarioRepository usuarioRepository,
            StreakPeriodService streakPeriodService, IAService iaService) {
        this.relatoDiaRepository = relatoDiaRepository;
        this.usuarioRepository = usuarioRepository;
        this.streakPeriodService = streakPeriodService;
        this.iaService = iaService;
    }

    @Transactional
    public RelatoDia criar(RelatoDia relato, Long usuarioId) {

        validaRelatoDia(relato);

        // acha o usuario pelo id para relacionar ao relato
        Usuario usuario = validaUsuarioExistente(usuarioId);

        relato.setId(null);
        relato.setUsuario(usuario);

        streakPeriodService.setStreakPeriod(usuarioId);

        return this.relatoDiaRepository.save(relato);

    }

    public RelatoDia retornarRelatoEspecificoPorUsuario(Long relatoId, Long usuarioId) {
        // verifica se o usuário existe
        validaUsuarioExistente(usuarioId);

        return this.relatoDiaRepository.findByIdAndUsuarioId(relatoId, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Não foi possível encontrar o relato com o ID informado para esse usuário."));

    }

    public List<RelatoDia> retornarRelatosPorUsuario(Long usuarioId) {

        // verifica se o usuário existe
        validaUsuarioExistente(usuarioId);

        // verifica se usuario + relato já existem
        if (!this.relatoDiaRepository.existsByUsuarioId(usuarioId)) {
            throw new ResourceNotFoundException("Não foi possível encontrar relatos para esse usuário.");
        } else {
            return this.relatoDiaRepository.findAllByUsuarioId(usuarioId);
        }

    }

    @Transactional
    public void deletar(Long relatoId, Long usuarioId) {
        // verifica se o usuário existe
        validaUsuarioExistente(usuarioId);

        RelatoDia relato = this.relatoDiaRepository.findByIdAndUsuarioId(relatoId, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Não foi possível encontrar o relato com o ID informado para esse usuário."));

        this.relatoDiaRepository.delete(relato);

    }

    @Transactional
    public RelatoDia editar(RelatoDiaEditarDto relatoEditado, Long relatoId, Long usuarioId) {
        // verifica se o usuário existe
        validaUsuarioExistente(usuarioId);

        RelatoDia relato = this.relatoDiaRepository.findByIdAndUsuarioId(relatoId, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Não foi possível encontrar o relato com o ID informado para esse usuário."));

        relato.From(relatoEditado);

        this.relatoDiaRepository.save(relato);

        return relato;

    }

    public String criarPromptComContexto(Long usuarioId, LocalDate data){
        List<RelatoDia> relatos7dias = this.relatoDiaRepository.findAllByUsuarioIdAndDataRegistroBetween(usuarioId, data.minusDays(7), data);

        if(relatos7dias.isEmpty()){
            throw new ResourceNotFoundException("Não existe nenhum relato do dia nos últimos 7 dias.");
        }

        return this.iaService.gerarPromptSugestoesRelatoDia(relatos7dias);
    }

    public String criarSugestaoRelatoDia(Long usuarioId, LocalDate data) throws IOException, InterruptedException {
        String prompt = this.criarPromptComContexto(usuarioId, LocalDate.now());
        GeminiResponseDTO responseDTO = this.iaService.retornarSugestoesRelatoDia(prompt);
        return this.iaService.retornarStringSugestao(responseDTO);
    }


    private void validaRelatoDia(RelatoDia relatoDia) {
        List<String> erros = new ArrayList<>();

        if (relatoDia.getDataRegistro() == null) {
            erros.add("A data de registro é obrigatória.");
        } else if (relatoDia.getDataRegistro().isAfter(LocalDate.now())) {
            erros.add("A data de registro não pode ser futura.");
        }

        if (relatoDia.getTitulo() == null || relatoDia.getTitulo().isBlank()) {
            erros.add("O título é obrigatório.");
        }

        if (relatoDia.getConteudoHtml() == null || relatoDia.getConteudoHtml().isBlank()) {
            erros.add("O conteúdo do relato é obrigatório.");
        }

        if (!erros.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", erros));
        }
    }

    private Usuario validaUsuarioExistente(Long usuarioId) {
        Usuario usuario = this.usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("O usuário responsável não existe."));
        return usuario;
    }
}

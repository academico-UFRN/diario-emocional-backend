package diario_emocional.ufrn.framework.service;

import diario_emocional.ufrn.framework.dto.IA.IAResponseCriarDTO;
import diario_emocional.ufrn.framework.dto.IA.ChatResponseDTO;
import diario_emocional.ufrn.framework.dto.IA.ChatResumoDTO;
import diario_emocional.ufrn.framework.dto.IA.IAResponseDTO;
import diario_emocional.ufrn.framework.entity.Avaliacao;
import diario_emocional.ufrn.framework.entity.Chat;
import diario_emocional.ufrn.framework.entity.Mensagem;
import diario_emocional.ufrn.framework.entity.Usuario;
import diario_emocional.ufrn.framework.entity.UsuarioInstancia;
import diario_emocional.ufrn.framework.enums.Instancia;
import diario_emocional.ufrn.framework.enums.MensagemRole;
import diario_emocional.ufrn.framework.exception.ChatConcluidoException;
import diario_emocional.ufrn.framework.exception.ForbiddenException;
import diario_emocional.ufrn.framework.exception.InstanciaNaoConfiguradaException;
import diario_emocional.ufrn.framework.exception.ResourceNotFoundException;
import diario_emocional.ufrn.framework.mapper.ChatMapper;
import diario_emocional.ufrn.framework.repository.ChatRepository;
import diario_emocional.ufrn.framework.repository.MensagemRepository;
import diario_emocional.ufrn.framework.repository.UsuarioInstanciaRepository;
import diario_emocional.ufrn.framework.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ChatService {
    ChatRepository chatRepository;
    MensagemRepository mensagemRepository;
    UsuarioRepository usuarioRepository;
    AvaliacaoContextoService avaliacaoContextoService;
    UsuarioInstanciaRepository usuarioInstanciaRepository;
    IAService iaService;
    ChatMapper chatMapper;

    public ChatService(ChatRepository chatRepository, IAService iaService, MensagemRepository mensagemRepository,
            UsuarioRepository usuarioRepository, AvaliacaoContextoService avaliacaoContextoService,
            UsuarioInstanciaRepository usuarioInstanciaRepository, ChatMapper chatMapper) {
        this.chatRepository = chatRepository;
        this.iaService = iaService;
        this.mensagemRepository = mensagemRepository;
        this.usuarioRepository = usuarioRepository;
        this.avaliacaoContextoService = avaliacaoContextoService;
        this.usuarioInstanciaRepository = usuarioInstanciaRepository;
        this.chatMapper = chatMapper;
    }

    @Transactional
    public ChatResponseDTO criar(
            String mensagem,
            Instancia instancia,
            Long usuarioId
    ) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com o ID: " + usuarioId));

        validarInstanciaDoUsuario(usuario, instancia);

        List<Avaliacao> ultimasAvaliacoes = avaliacaoContextoService.buscarRecentes(usuario, instancia);

        IAResponseCriarDTO resposta =
                iaService.gerarPrimeiraRespostaNoChatSocratico(
                        instancia,
                        mensagem,
                        ultimasAvaliacoes
                );

        Chat chat = new Chat(resposta.titulo(), usuario, instancia);

        Mensagem mensagem_user = new Mensagem(MensagemRole.USER, mensagem, chat);
        Mensagem mensagem_ia = new Mensagem(MensagemRole.IA, resposta.pergunta(), chat);

        chat.addMessage(mensagem_user);
        chat.addMessage(mensagem_ia);
        chat.setConcluiu(resposta.concluiu());

        return chatMapper.toDTO(chatRepository.save(chat));
    }

    @Transactional
    public ChatResponseDTO chat(String mensagem, UUID chatId, Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com o ID: " + usuarioId));

        Chat chat = chatRepository.findByIdAndUsuario(chatId, usuario)
                .orElseThrow(() -> new ResourceNotFoundException("Chat não encontrado com o ID: " + chatId));
        if (Boolean.TRUE.equals(chat.getConcluiu())) {
            throw new ChatConcluidoException("Não é possível enviar mensagens para um chat concluído.");
        }

        Instancia instancia = chat.getInstancia();
        if (instancia == null) {
            throw new InstanciaNaoConfiguradaException(
                    "O chat não possui uma instância configurada.");
        }

        List<Mensagem> listaDeMensagens = mensagemRepository.findTop10ByChatIdOrderByCriadoEmDesc(chatId);
        List<Avaliacao> ultimasAvaliacoes = avaliacaoContextoService.buscarRecentes(usuario, instancia);

        IAResponseDTO resposta = iaService.gerarRespostaNoChatSocratico(
                instancia,
                chat.getTitulo(),
                mensagem,
                listaDeMensagens,
                ultimasAvaliacoes
        );

        Mensagem mensagem_user = new Mensagem(MensagemRole.USER, mensagem, chat);
        Mensagem mensagem_ia = new Mensagem(MensagemRole.IA, resposta.pergunta(), chat);

        chat.addMessage(mensagem_user);
        chat.addMessage(mensagem_ia);
        chat.setConcluiu(resposta.concluiu());

        return chatMapper.toDTO(chatRepository.save(chat));
    }

    private void validarInstanciaDoUsuario(
            Usuario usuario,
            Instancia instancia
    ) {
        if (instancia == null) {
            throw new IllegalArgumentException(
                    "A instância deve ser informada.");
        }

        UsuarioInstancia usuarioInstancia =
                usuarioInstanciaRepository.findByUsuario(usuario)
                        .orElseThrow(() -> new InstanciaNaoConfiguradaException(
                                "O usuário não possui uma instância configurada."));

        if (usuarioInstancia.getInstancia() != instancia) {
            throw new ForbiddenException(
                    "O usuário não pertence à instância informada.");
        }
    }

    public List<ChatResumoDTO> buscar(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com o ID: " + usuarioId));

        return chatRepository.findResumoByUsuario(usuario);
    }

    @Transactional
    public ChatResponseDTO buscarUnico(UUID chatId) {
        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat não encontrado com o ID: " + chatId));

        return chatMapper.toDTO(chat);
    }

    @Transactional
    public void deletar(UUID chatId) {
        chatRepository.deleteById(chatId);
    }
}

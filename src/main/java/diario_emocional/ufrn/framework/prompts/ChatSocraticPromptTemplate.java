package diario_emocional.ufrn.framework.prompts;

import diario_emocional.ufrn.framework.entity.Avaliacao;
import java.util.List;

public class ChatSocraticPromptTemplate<T extends Avaliacao> extends SocraticPromptTemplate<T> {

    private final String tema;
    private final boolean solicitarTitulo;

    public ChatSocraticPromptTemplate(
            String tema,
            String historico,
            String mensagemAtual,
            List<? extends T> ultimasAvaliacoes,
            boolean solicitarTitulo,
            SocraticPromptSpecialization<T> especializacao
    ) {
        super(historico, mensagemAtual, ultimasAvaliacoes, especializacao);
        this.tema = tema;
        this.solicitarTitulo = solicitarTitulo;
    }

    @Override
    protected String promptGeral() {
        return """
                Ajude a pessoa a refletir sobre o tema ou problema abaixo, respeitando
                a síntese das avaliações recentes e as orientações do domínio configuradas:
                %s
                """.formatted(tema);
    }

    @Override
    protected String retornoJson() {
        String retorno = super.retornoJson();
        if (!solicitarTitulo) {
            return retorno;
        }

        return retorno + """

                Como esta é a primeira interação, inclua também o campo "titulo" com
                um título curto e representativo do tema.
                """;
    }
}
package diario_emocional.ufrn.framework.prompts;

import diario_emocional.ufrn.framework.entity.Avaliacao;
import java.util.List;

public interface SocraticPromptSpecialization<T extends Avaliacao> {

    String papelETomDeVoz();

    String sintetizarAvaliacoes(List<? extends T> ultimasAvaliacoes);

    String avaliarGatilhosDeSeguranca(String mensagemAtual, List<? extends T> ultimasAvaliacoes);

    String criterioDeConclusao();
}
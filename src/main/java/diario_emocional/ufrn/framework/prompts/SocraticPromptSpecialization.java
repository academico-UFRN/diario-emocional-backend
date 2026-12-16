package diario_emocional.ufrn.framework.prompts;

import diario_emocional.ufrn.framework.entity.Avaliacao;
import diario_emocional.ufrn.framework.enums.Instancia;

import java.util.List;

public interface SocraticPromptSpecialization<T extends Avaliacao> {

    Instancia instancia();

    String papelETomDeVoz();

    String sintetizarAvaliacoes(List<? extends T> ultimasAvaliacoes);

    String avaliarGatilhosDeSeguranca(String mensagemAtual, List<? extends T> ultimasAvaliacoes);

    String criterioDeConclusao();
}
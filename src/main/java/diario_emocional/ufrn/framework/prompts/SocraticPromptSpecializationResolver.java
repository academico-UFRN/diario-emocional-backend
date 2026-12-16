package diario_emocional.ufrn.framework.prompts;

import diario_emocional.ufrn.framework.entity.Avaliacao;
import diario_emocional.ufrn.framework.enums.Instancia;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class SocraticPromptSpecializationResolver {

    private final Map<Instancia, SocraticPromptSpecialization<Avaliacao>> especializacoes;

    public SocraticPromptSpecializationResolver(List<SocraticPromptSpecialization<Avaliacao>> especializacoes) {
        this.especializacoes = especializacoes.stream()
                .collect(Collectors.toUnmodifiableMap(
                        SocraticPromptSpecialization::instancia,
                        Function.identity()
                ));
    }

    public SocraticPromptSpecialization<Avaliacao> resolver(
            Instancia instancia
    ) {
        if (instancia == null) {
            throw new IllegalArgumentException(
                    "A instância deve ser informada.");
        }

        SocraticPromptSpecialization<Avaliacao> especializacao =
                especializacoes.get(instancia);

        if (especializacao == null) {
            throw new IllegalStateException(
                    "Não existe especialização socrática para a instância "
                            + instancia + ".");
        }

        return especializacao;
    }
}

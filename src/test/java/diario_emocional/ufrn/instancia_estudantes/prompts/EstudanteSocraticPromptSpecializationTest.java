package diario_emocional.ufrn.instancia_estudantes.prompts;

import diario_emocional.ufrn.framework.entity.Avaliacao;
import diario_emocional.ufrn.framework.entity.Sentimento;
import diario_emocional.ufrn.framework.prompts.ChatSocraticPromptTemplate;
import diario_emocional.ufrn.instancia_estudantes.entity.AvaliacaoEstudante;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EstudanteSocraticPromptSpecializationTest {

    private final EstudanteSocraticPromptSpecialization especializacao =
            new EstudanteSocraticPromptSpecialization();

    @Test
    void sintetizaAvaliacoesSemNulos() {
        AvaliacaoEstudante avaliacao = new AvaliacaoEstudante(
                2,
                "Estou com dificuldades no trabalho da faculdade",
                List.of("Prazo"),
                List.of(new Sentimento("ANSIOSO", 4))
        );
        avaliacao.setDataRegistro(LocalDate.of(2026, 11, 28));

        String sintese = especializacao.sintetizarAvaliacoes(List.<Avaliacao>of(avaliacao));

        assertTrue(sintese.contains("Média da avaliação do dia"));
        assertTrue(sintese.contains("ANSIOSO"));
        assertTrue(sintese.contains("Prazo"));
    }

    @Test
    void indicaGatilhoCriticoNasAvaliacoesRecentes() {
        AvaliacaoEstudante avaliacao = new AvaliacaoEstudante(
                1,
                "Não consigo estudar",
                List.of(),
                List.of()
        );
        avaliacao.setDataRegistro(LocalDate.of(2026, 11, 28));

        String regras = especializacao.avaliarGatilhosDeSeguranca(
                "Hoje estou bem",
                List.<Avaliacao>of(avaliacao)
        );

        assertTrue(regras.contains("GATILHO DE ACOLHIMENTO ATIVO"));
    }

    @Test
    void aceitaListasEEntidadesSemDadosOpcionais() {
        String sintese = especializacao.sintetizarAvaliacoes(List.of());
        assertTrue(sintese.contains("não possui avaliações"));

        String regras = especializacao.avaliarGatilhosDeSeguranca("Olá", null);
        assertFalse(regras.isBlank());
    }

    @Test
    void montaPromptSocraticoComEspecializacao() {
        ChatSocraticPromptTemplate<Avaliacao> template = new ChatSocraticPromptTemplate<>(
                "Organização dos estudos",
                "[]",
                "Tenho medo de não conseguir terminar",
                List.of(),
                false,
                especializacao
        );

        String prompt = template.montarPrompt();

        assertTrue(prompt.contains("mentor acadêmico"));
        assertTrue(prompt.contains("ANÁLISE DAS AVALIAÇÕES"));
        assertTrue(prompt.contains("CRITÉRIO DE CONCLUSÃO"));
        assertFalse(prompt.contains("GATILHO DE ACOLHIMENTO ATIVO"));
    }
}

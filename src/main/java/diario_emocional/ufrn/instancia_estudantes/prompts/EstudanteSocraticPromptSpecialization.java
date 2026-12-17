package diario_emocional.ufrn.instancia_estudantes.prompts;

import diario_emocional.ufrn.framework.entity.Sentimento;
import diario_emocional.ufrn.framework.entity.Avaliacao;
import diario_emocional.ufrn.framework.enums.Instancia;
import diario_emocional.ufrn.framework.prompts.SocraticPromptSpecialization;
import diario_emocional.ufrn.instancia_estudantes.entity.AvaliacaoEstudante;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class EstudanteSocraticPromptSpecialization implements SocraticPromptSpecialization<Avaliacao> {

    @Override
    public Instancia instancia() {
        return Instancia.ESTUDANTE;
    }

    private List<AvaliacaoEstudante> filtrarAvaliacoesEstudante(
                List<? extends Avaliacao> avaliacoes
    ){
        if (avaliacoes == null) {
            return List.of();
        }

        return avaliacoes.stream()
            .filter(AvaliacaoEstudante.class::isInstance)
            .map(AvaliacaoEstudante.class::cast)
            .toList();
    }
        
    @Override
    public String papelETomDeVoz() {
        return """
                Atue como um mentor acadêmico acolhedor, paciente e didático.
                Use os registros de avaliação emocional, sentimentos e gatilhos acadêmicos
                para ajudar o estudante a identificar padrões entre sua rotina de estudos,
                prazos e bem-estar, incentivando a autogestão sem julgamentos.
                """;
    }

    @Override
    public String sintetizarAvaliacoes(List<? extends Avaliacao> ultimasAvaliacoes) {
        List<AvaliacaoEstudante> avaliacoesEstudante = filtrarAvaliacoesEstudante(ultimasAvaliacoes);

        if (avaliacoesEstudante.isEmpty()) {
            return "O estudante ainda não possui avaliações registradas.";
        }

        List<AvaliacaoEstudante> ordenadas = avaliacoesEstudante.stream()
                .filter(a -> a.getDataRegistro() != null)
                .sorted(Comparator.comparing(AvaliacaoEstudante::getDataRegistro)
                        .thenComparing(AvaliacaoEstudante::getId, Comparator.nullsFirst(Comparator.naturalOrder()))
                        .reversed())
                .limit(7)
                .toList();
        if (ordenadas.isEmpty()) {
            return "O estudante ainda não possui avaliações registradas.";
        }

        // 1. Calcula a média da nota do dia (avaliacaoDia)
        double mediaNota = ordenadas.stream()
                .filter(a -> a.getAvaliacaoDia() != null)
                .mapToInt(AvaliacaoEstudante::getAvaliacaoDia)
                .average()
                .orElse(0.0);

        // 2. Identifica os sentimentos mais recorrentes nas últimas avaliações
        String sentimentosRecorrentes = ordenadas.stream()
                .flatMap(a -> a.getSentimentos() == null
                        ? java.util.stream.Stream.empty()
                        : a.getSentimentos().stream())
                .map(Sentimento::getSentimento)
                .filter(nome -> nome != null && !nome.isBlank())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(3)
                .map(e -> e.getKey() + " (" + e.getValue() + "x)")
                .collect(Collectors.joining(", "));

        // 3. Identifica os gatilhos acadêmicos/pessoais mais frequentes
        String gatilhosRecorrentes = ordenadas.stream()
                .flatMap(a -> a.getGatilhos() == null
                        ? java.util.stream.Stream.empty()
                        : a.getGatilhos().stream())
                .filter(gatilho -> gatilho != null && !gatilho.isBlank())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(3)
                .map(e -> e.getKey() + " (" + e.getValue() + "x)")
                .collect(Collectors.joining(", "));

        // 4. Resume os registros diários mais recentes com textoLivre
        String detalhesDias = ordenadas.stream()
                .limit(3)
                .map(a -> "- Data %s | Nota do dia: %s | Sentimentos: %s | Gatilhos: %s | Relato: %s".formatted(
                        a.getDataRegistro(),
                        a.getAvaliacaoDia() != null ? a.getAvaliacaoDia() : "N/A",
                        a.getSentimentos() == null || a.getSentimentos().isEmpty() ? "nenhum" : a.getSentimentos(),
                        a.getGatilhos() == null || a.getGatilhos().isEmpty() ? "nenhum" : String.join(", ", a.getGatilhos()),
                        (a.getTextoLivre() != null && !a.getTextoLivre().isBlank()) ? a.getTextoLivre() : "sem texto"
                ))
                .collect(Collectors.joining("\n"));

        return """
                Média da avaliação do dia nos últimos %d registros: %.1f
                Sentimentos mais frequentes: %s
                Gatilhos mais recorrentes: %s
                Registros mais recentes:
                %s
                INSTRUÇÃO PARA USAR OS DADOS: Na próxima pergunta, cite explicitamente
                pelo menos um dado real acima, por exemplo a média da avaliação do dia,
                um sentimento recorrente, um gatilho acadêmico ou o conteúdo de um registro recente.
                Não invente números nem atribua ao estudante fatos que não aparecem nos registros.
                Formule o dado de forma breve e conecte-o ao bloqueio ou à próxima ação acadêmica.
                """.formatted(
                ordenadas.size(),
                mediaNota,
                sentimentosRecorrentes.isBlank() ? "não informados" : sentimentosRecorrentes,
                gatilhosRecorrentes.isBlank() ? "não informados" : gatilhosRecorrentes,
                detalhesDias
        );
    }

    @Override
    public String avaliarGatilhosDeSeguranca(String mensagemAtual, List<? extends Avaliacao> ultimasAvaliacoes) {
        String base = "Nunca resolva exercícios, escreva trabalhos acadêmicos nem monte cronogramas prontos pelo aluno; conduza-o com perguntas.";

        List<AvaliacaoEstudante> avaliacoesEstudante = filtrarAvaliacoesEstudante(ultimasAvaliacoes);
        // GATILHO 1
        boolean notaCriticaRecente = avaliacoesEstudante.stream()
                .filter(a -> a.getDataRegistro() != null)
                .sorted(Comparator.comparing(AvaliacaoEstudante::getDataRegistro)
                        .thenComparing(AvaliacaoEstudante::getId, Comparator.nullsFirst(Comparator.naturalOrder()))
                        .reversed())
                .limit(3)
                .anyMatch(a -> a.getAvaliacaoDia() != null && a.getAvaliacaoDia() <= 2);

        // GATILHO 2
        String texto = mensagemAtual != null ? mensagemAtual.toLowerCase() : "";
        boolean relatoDeCrise = texto.contains("desistir") || texto.contains("crise")
                || texto.contains("não aguento") || texto.contains("pânico");

        if (notaCriticaRecente || relatoDeCrise) {
            return base + """

                    GATILHO DE ACOLHIMENTO ATIVO: Os registros recentes apontam queda acentuada
                    na avaliação do dia ou sofrimento emocional intenso. Valide o sentimento sem
                    minimizar e sugira buscar o apoio psicopedagógico ou psicológico da instituição.
                    """;
        }
        return base;
    }

    @Override
    public String criterioDeConclusao() {
        return """
                Marque como concluída somente quando o estudante conseguir relacionar seus
                sentimentos ou gatilhos com o que está bloqueando sua rotina e definir por
                conta própria um próximo passo prático, ou quando indicar que não deseja continuar.
                """;
    }
}
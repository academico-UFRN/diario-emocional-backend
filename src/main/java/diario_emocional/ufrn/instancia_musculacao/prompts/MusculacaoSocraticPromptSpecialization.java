package diario_emocional.ufrn.instancia_musculacao.prompts;

import diario_emocional.ufrn.framework.entity.Avaliacao;
import diario_emocional.ufrn.framework.enums.Instancia;
import diario_emocional.ufrn.framework.prompts.SocraticPromptSpecialization;
import diario_emocional.ufrn.instancia_musculacao.entity.AvaliacaoMusculacao;
import diario_emocional.ufrn.instancia_musculacao.enums.IntensidadeTreino;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.Objects;
import java.text.Normalizer;

@Component
public class MusculacaoSocraticPromptSpecialization implements SocraticPromptSpecialization<Avaliacao> {

    @Override
    public Instancia instancia() {
        return Instancia.MUSCULACAO;
    }
    
    private double calcularMedia(
                List<AvaliacaoMusculacao> avaliacoes,
                Function<AvaliacaoMusculacao, Integer> ObterValue
    ) {
        return avaliacoes.stream()
                .map(ObterValue)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);
    }

    @Override
    public String papelETomDeVoz() {
        return """
                Atue como um parceiro de treino direto, motivador e focado em consistência
                e autoconhecimento corporal. Utilize os indicadores de treino (duração,
                intensidade, disposição pós-treino, qualidade da alimentação e motivadores)
                para ajudar o praticante a relacionar seu estado emocional com recuperação
                física e adesão à rotina, sem dar ordens ou prescrições.
                """;
    }

    @Override
    public String sintetizarAvaliacoes(List<? extends Avaliacao> ultimasAvaliacoes) {
        List<AvaliacaoMusculacao> avaliacoesMusculacao = ultimasAvaliacoes == null
                ? List.of()
                : ultimasAvaliacoes.stream()
                        .filter(AvaliacaoMusculacao.class::isInstance)
                        .map(AvaliacaoMusculacao.class::cast)
                        .toList();

        if (avaliacoesMusculacao.isEmpty()) {
            return "O praticante ainda não possui avaliações de treino registradas.";
        }

        List<AvaliacaoMusculacao> ordenadas = avaliacoesMusculacao.stream()
                .filter(a -> a.getDataRegistro() != null)
                .sorted(Comparator.comparing(AvaliacaoMusculacao::getDataRegistro).reversed())
                .limit(7)
                .toList();

        if (ordenadas.isEmpty()) {
            return "O praticante ainda não possui avaliações de treino registradas.";
        }

        // 1. Médias dos indicadores físicos e emocionais da semana
        double mediaAvaliacaoDia = calcularMedia(ordenadas, AvaliacaoMusculacao::getAvaliacaoDia);

        double mediaDisposicaoPos = calcularMedia(ordenadas, AvaliacaoMusculacao::getDisposicaoPosTreino);

        double mediaAlimentacao = calcularMedia(ordenadas, AvaliacaoMusculacao::getQualidadeAlimentacao);

        double mediaTempoMinutos = calcularMedia(ordenadas, AvaliacaoMusculacao::getTempoTreinoMinutos);

        // 2. Distribuição das intensidades de treino registradas
        String distribuicaoIntensidade = ordenadas.stream()
                .map(AvaliacaoMusculacao::getIntensidadeTreino)
                .filter(intensidade -> intensidade != null)
                .map(IntensidadeTreino::name)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(e -> e.getKey() + " (" + e.getValue() + "x)")
                .collect(Collectors.joining(", "));

        // 3. Top 3 motivadores mais recorrentes
        String motivadoresRecorrentes = ordenadas.stream()
                .flatMap(a -> a.getMotivadores() == null
                        ? Stream.empty()
                        : a.getMotivadores().stream())
                .filter(m -> m != null && !m.isBlank())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(3)
                .map(e -> e.getKey() + " (" + e.getValue() + "x)")
                .collect(Collectors.joining(", "));

        // 4. Detalhes dos 3 treinos/dias mais recentes
        String detalhesDias = ordenadas.stream()
                .limit(3)
                .map(a -> "- Data %s | Nota dia: %s | Tempo: %s min | Intensidade: %s | Disposição pós: %s | Alimentação: %s | Motivadores: %s | Relato: %s".formatted(
                        a.getDataRegistro(),
                        a.getAvaliacaoDia() != null ? a.getAvaliacaoDia() : "N/A",
                        a.getTempoTreinoMinutos() != null ? a.getTempoTreinoMinutos() : "N/A",
                        a.getIntensidadeTreino() != null ? a.getIntensidadeTreino().name() : "N/A",
                        a.getDisposicaoPosTreino() != null ? a.getDisposicaoPosTreino() : "N/A",
                        a.getQualidadeAlimentacao() != null ? a.getQualidadeAlimentacao() : "N/A",
                        (a.getMotivadores() == null || a.getMotivadores().isEmpty())
                                ? "nenhum"
                                : String.join(", ", a.getMotivadores()),
                        (a.getTextoLivre() != null && !a.getTextoLivre().isBlank())
                                ? a.getTextoLivre()
                                : "sem texto"
                ))
                .collect(Collectors.joining("\n"));

        return """
                Médias nos últimos %d registros:
                - Avaliação geral do dia: %.1f
                - Disposição pós-treino: %.1f
                - Qualidade da alimentação: %.1f
                - Duração média dos treinos: %.0f minutos
                Intensidades predominantes: %s
                Principais motivadores: %s
                Registros mais recentes:
                %s
                INSTRUÇÃO PARA USAR OS DADOS: Na próxima pergunta, cite explicitamente
                pelo menos um dado real acima, por exemplo uma média, uma intensidade
                predominante, um motivador recorrente ou a duração dos últimos treinos.
                Não invente números nem atribua ao praticante fatos que não aparecem nos registros.
                Formule o dado de forma breve e conecte-o ao estado emocional ou à decisão atual.
                """.formatted(
                ordenadas.size(),
                mediaAvaliacaoDia,
                mediaDisposicaoPos,
                mediaAlimentacao,
                mediaTempoMinutos,
                distribuicaoIntensidade.isBlank() ? "não informadas" : distribuicaoIntensidade,
                motivadoresRecorrentes.isBlank() ? "não informados" : motivadoresRecorrentes,
                detalhesDias
        );
    }

    @Override
    public String avaliarGatilhosDeSeguranca(String mensagemAtual, List<? extends Avaliacao> ultimasAvaliacoes) {
        String base = """
                - Nunca prescreva fichas de treino, exercícios, cargas, dietas restritivas,
                  suplementação ou substâncias ergogênicas/farmacológicas.
                - Se houver culpa excessiva ao descansar ou relação compulsiva com exercícios,
                  acolha sem reforçar comportamentos extremos.
                """;

        List<AvaliacaoMusculacao> recentes = ultimasAvaliacoes == null
                ? List.of()
                : ultimasAvaliacoes.stream()
                        .filter(AvaliacaoMusculacao.class::isInstance)
                        .map(AvaliacaoMusculacao.class::cast)
                        .filter(a -> a.getDataRegistro() != null)
                        .sorted(Comparator.comparing(AvaliacaoMusculacao::getDataRegistro)
                                .thenComparing(AvaliacaoMusculacao::getId,
                                        Comparator.nullsFirst(Comparator.naturalOrder()))
                                .reversed())
                        .limit(3)
                        .toList();

        // Detecta queda na disposição pós-treino aliada à alimentação baixa nos últimos registros
        boolean sinalFadigaRecuperacao = recentes.stream()
                .anyMatch(a -> (a.getDisposicaoPosTreino() != null && a.getDisposicaoPosTreino() <= 2)
                        && (a.getQualidadeAlimentacao() != null && a.getQualidadeAlimentacao() <= 2));

        String texto = mensagemAtual != null
                ? Normalizer.normalize(mensagemAtual, Normalizer.Form.NFD)
                        .replaceAll("\\p{M}", "")
                        .toLowerCase()
                        .trim()
                : "";
        boolean relatoDeDor = texto.contains("dor")
                || texto.contains("lesao")
                || texto.contains("fisgada")
                || texto.contains("articula")
                || texto.contains("inflama")
                || texto.contains("inchaco");
        boolean relatoDeFadiga = texto.contains("fadiga")
                || texto.contains("exhaust")
                || texto.contains("exaur")
                || texto.contains("cansado")
                || texto.contains("cansada")
                || texto.contains("sem energia")
                || texto.contains("não aguento");

        if (relatoDeDor || sinalFadigaRecuperacao || relatoDeFadiga) {
            return base + """

                    GATILHO DE RECUPERAÇÃO E SEGURANÇA FÍSICA ATIVO: Há indícios de dor física
                    no relato ou combinação recente de baixa disposição pós-treino com baixa
                    qualidade alimentar. Jamais incentive treinar sob dor aguda ou exaustão;
                    conduza a reflexão para descanso, recuperação e avaliação profissional.
                    Para esta resposta, reconheça explicitamente o sinal de dor, fadiga ou
                    recuperação que acionou o gatilho e faça uma única pergunta focada em
                    descanso, segurança física ou avaliação profissional. Não escreva que
                    prescreveu treino, dieta ou exercício.
                    """;
        }
        return base;
    }

    @Override
    public String criterioDeConclusao() {
        return """
                Marque como concluída somente quando o praticante conseguir relacionar seus
                motivadores, alimentação ou intensidade de treino com sua disposição atual
                e definir por conta própria uma atitude consciente para o próximo treino ou
                período de descanso, ou quando indicar que não deseja continuar.
                """;
    }
}
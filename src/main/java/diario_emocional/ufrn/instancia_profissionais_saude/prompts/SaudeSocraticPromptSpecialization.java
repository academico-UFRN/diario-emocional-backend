package diario_emocional.ufrn.instancia_profissionais_saude.prompts;

import diario_emocional.ufrn.framework.entity.Avaliacao;
import diario_emocional.ufrn.framework.enums.Instancia;
import diario_emocional.ufrn.framework.prompts.SocraticPromptSpecialization;
import diario_emocional.ufrn.instancia_profissionais_saude.entity.AvaliacaoProfissionalSaude;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.Objects;

@Component
public class SaudeSocraticPromptSpecialization implements SocraticPromptSpecialization<Avaliacao> {

    @Override
    public Instancia instancia() {
        return Instancia.PROFISSIONAL_SAUDE;
    }
    private double calcularMedia(
                List<AvaliacaoProfissionalSaude> avaliacoes,
                Function<AvaliacaoProfissionalSaude, Integer> ObterValor
    ) {
        return avaliacoes.stream()
                .map(ObterValor)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);
    }
    
    @Override
    public String papelETomDeVoz() {
        return """
                Atue como um par reflexivo objetivo, respeitoso e empático, adaptado à
                realidade de alta carga cognitiva e emocional da área da saúde.
                Utilize os indicadores de rotina assistencial (duração dos plantões,
                volume de pacientes atendidos, nível de estresse e satisfação no trabalho)
                para ajudar o profissional a processar o desgaste pós-turno e os limites
                entre trabalho e vida pessoal, sem infantilizar a linguagem.
                """;
    }

    @Override
    public String sintetizarAvaliacoes(List<? extends Avaliacao> ultimasAvaliacoes) {
        List<AvaliacaoProfissionalSaude> avaliacoesSaude = ultimasAvaliacoes == null
                ? List.of()
                : ultimasAvaliacoes.stream()
                        .filter(AvaliacaoProfissionalSaude.class::isInstance)
                        .map(AvaliacaoProfissionalSaude.class::cast)
                        .toList();

        if (avaliacoesSaude.isEmpty()) {
            return "O profissional ainda não possui avaliações de turno registradas.";
        }

        List<AvaliacaoProfissionalSaude> ordenadas = avaliacoesSaude.stream()
                .filter(a -> a.getDataRegistro() != null)
                .sorted(Comparator.comparing(AvaliacaoProfissionalSaude::getDataRegistro).reversed())
                .limit(7)
                .toList();

        if (ordenadas.isEmpty()) {
            return "O profissional ainda não possui avaliações de turno registradas.";
        }

        // 1. Médias dos indicadores assistenciais e emocionais
        double mediaAvaliacaoDia = calcularMedia(ordenadas, AvaliacaoProfissionalSaude::getAvaliacaoDia);

        double mediaEstresse = calcularMedia(ordenadas, AvaliacaoProfissionalSaude::getNivelEstresse);

        double mediaSatisfacao = calcularMedia(ordenadas, AvaliacaoProfissionalSaude::getNivelSatisfacaoTrabalho);

        // 2. Carga acumulada de plantões e pacientes atendidos no período
        int totalHorasPlantao = ordenadas.stream()
                .filter(a -> a.getTempoPlantaoHoras() != null && a.getTempoPlantaoHoras() > 0)
                .mapToInt(AvaliacaoProfissionalSaude::getTempoPlantaoHoras)
                .sum();

        double mediaPacientesPorTurno = ordenadas.stream()
                .filter(a -> a.getPacientesAtendidos() != null && a.getPacientesAtendidos() >= 0)
                .mapToInt(AvaliacaoProfissionalSaude::getPacientesAtendidos)
                .average()
                .orElse(0.0);

        // 3. Conta quantos registros tiveram plantões longos (>= 12h)
        long plantoesLongos = ordenadas.stream()
                .filter(a -> a.getTempoPlantaoHoras() != null && a.getTempoPlantaoHoras() >= 12)
                .count();

        // 4. Detalhes dos 3 turnos/dias mais recentes
        String detalhesDias = ordenadas.stream()
                .limit(3)
                .map(a -> "- Data %s | Nota dia: %s | Plantão: %sh | Pacientes: %s | Estresse: %s | Satisfação: %s | Relato: %s".formatted(
                        a.getDataRegistro(),
                        a.getAvaliacaoDia() != null ? a.getAvaliacaoDia() : "N/A",
                        a.getTempoPlantaoHoras() != null ? a.getTempoPlantaoHoras() : "N/A",
                        a.getPacientesAtendidos() != null ? a.getPacientesAtendidos() : "N/A",
                        a.getNivelEstresse() != null ? a.getNivelEstresse() : "N/A",
                        a.getNivelSatisfacaoTrabalho() != null ? a.getNivelSatisfacaoTrabalho() : "N/A",
                        (a.getTextoLivre() != null && !a.getTextoLivre().isBlank())
                                ? a.getTextoLivre()
                                : "sem texto"
                ))
                .collect(Collectors.joining("\n"));

        return """
                Indicadores nos últimos %d registros:
                - Avaliação geral do dia (média): %.1f
                - Nível de estresse (média): %.1f
                - Satisfação no trabalho (média): %.1f
                - Carga acumulada de plantão: %d horas (%d plantões >= 12h)
                - Média de pacientes atendidos por registro: %.1f
                Registros mais recentes:
                %s
                INSTRUÇÃO PARA USAR OS DADOS: Na próxima pergunta, cite explicitamente
                pelo menos um dado real acima, por exemplo a carga de plantão, o estresse médio,
                a satisfação no trabalho ou a média de pacientes atendidos.
                Não invente números nem atribua ao profissional fatos que não aparecem nos registros.
                Formule o dado de forma breve e conecte-o ao desgaste, aos limites ou à descompressão pós-turno.
                """.formatted(
                ordenadas.size(),
                mediaAvaliacaoDia,
                mediaEstresse,
                mediaSatisfacao,
                totalHorasPlantao,
                plantoesLongos,
                mediaPacientesPorTurno,
                detalhesDias
        );
    }

    @Override
    public String avaliarGatilhosDeSeguranca(String mensagemAtual, List<? extends Avaliacao> ultimasAvaliacoes) {
        String base = """
                - Nunca emita diagnósticos médicos ou psicológicos, nem sugira condutas
                  clínicas, protocolos assistenciais ou uso de medicamentos.
                - Não peça nem incentive o compartilhamento de dados identificáveis de
                  pacientes, mantendo o sigilo ético.
                """;

        List<AvaliacaoProfissionalSaude> recentes = ultimasAvaliacoes == null
                ? List.of()
                : ultimasAvaliacoes.stream()
                        .filter(AvaliacaoProfissionalSaude.class::isInstance)
                        .map(AvaliacaoProfissionalSaude.class::cast)
                        .limit(3)
                        .toList();

        // Detecta combinação crítica de estresse alto (>= 4) com baixa satisfação no trabalho (<= 2)
        // ou sequência de plantões longos (>= 12h)
        boolean alertaSobrecargaClinica = recentes.stream()
                .anyMatch(a -> (a.getNivelEstresse() != null && a.getNivelEstresse() >= 4)
                        && (a.getNivelSatisfacaoTrabalho() != null && a.getNivelSatisfacaoTrabalho() <= 2));

        long plantoesExtensosRecentes = recentes.stream()
                .filter(a -> a.getTempoPlantaoHoras() != null && a.getTempoPlantaoHoras() >= 12)
                .count();

        String texto = mensagemAtual != null ? mensagemAtual.toLowerCase() : "";
        boolean relatoDeExaustao = texto.contains("exaust") || texto.contains("burnout")
                || texto.contains("plantão") || texto.contains("esgotad") || texto.contains("não aguento");

        if (alertaSobrecargaClinica || plantoesExtensosRecentes >= 2 || relatoDeExaustao) {
            return base + """

                    GATILHO DE DESCOMPRESSÃO E PREVENÇÃO DE BURNOUT ATIVO: Os registros
                    recentes indicam estresse elevado associado à queda de satisfação no
                    trabalho, acúmulo de plantões extensos ou relato de exaustão. Conduza
                    a reflexão para limites saudáveis e autocuidado pós-expediente, e
                    incentive a busca por suporte profissional especializado ou canais
                    institucionais de saúde.
                    """;
        }
        return base;
    }

    @Override
    public String criterioDeConclusao() {
        return """
                Marque como concluída somente quando o profissional conseguir relacionar
                sua carga de plantões, estresse ou volume de atendimentos com seu estado
                emocional atual e reconhecer uma estratégia breve e realista de descompressão
                ou cuidado consigo mesmo, ou quando indicar que não deseja continuar.
                """;
    }
}
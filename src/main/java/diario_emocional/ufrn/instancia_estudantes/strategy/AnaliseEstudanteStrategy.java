
package diario_emocional.ufrn.instancia_estudantes.strategy;

import diario_emocional.ufrn.framework.entity.AtividadeObrigatoria;
import diario_emocional.ufrn.framework.entity.Avaliacao;
import diario_emocional.ufrn.framework.entity.RelatoDia;
import diario_emocional.ufrn.framework.entity.RelatoHigieneSono;
import diario_emocional.ufrn.framework.entity.Sentimento;
import diario_emocional.ufrn.framework.strategy.AnaliseContextoStrategy;
import diario_emocional.ufrn.instancia_estudantes.entity.AvaliacaoEstudante;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class AnaliseEstudanteStrategy
        extends AnaliseContextoStrategy {

    private static final List<String> PALAVRAS_ACADEMICAS =
            List.of(
                    "prova",
                    "trabalho",
                    "seminario",
                    "entrega",
                    "apresentacao"
            );

    @Override
    public String analisar(
            List<AtividadeObrigatoria> atividades,
            List<RelatoDia> relatos,
            List<RelatoHigieneSono> relatosSono,
            List<? extends Avaliacao> avaliacoes,
            LocalDate data) {

        StringBuilder contexto = new StringBuilder();

        contexto.append("ANÁLISE DA ROTINA ACADÊMICA\n");
        contexto.append(
                "Objetivo: relacionar a preparação acadêmica "
                        + "com os registros do dia anterior e do dia "
                        + "da atividade.\n");

        boolean encontrouAtividade = false;

        LocalDate inicio = data.minusDays(6);

        for (LocalDate dia = inicio;
             !dia.isAfter(data);
             dia = dia.plusDays(1)) {

            List<AtividadeObrigatoria> atividadesDoDia =
                    encontrarAtividadesDoDia(
                            atividades, dia, PALAVRAS_ACADEMICAS);

            for (AtividadeObrigatoria atividade : atividadesDoDia) {
                encontrouAtividade = true;

                contexto.append("\n================================\n");
                contexto.append("Data da atividade: ")
                        .append(dia).append("\n");
                contexto.append("Atividade acadêmica: ")
                        .append(atividade.getTitulo()).append("\n");

                LocalDate diaAnterior = dia.minusDays(1);

                contexto.append("\n--- DIA ANTERIOR À ATIVIDADE ---\n");
                contexto.append(formatarRegistrosDia(
                        diaAnterior, relatos, relatosSono));
                contexto.append(formatarAvaliacoes(
                        diaAnterior, avaliacoes));

                contexto.append("\n--- DIA DA ATIVIDADE ---\n");
                contexto.append(formatarRegistrosDia(
                        dia, relatos, relatosSono));
                contexto.append(formatarAvaliacoes(
                        dia, avaliacoes));

                contexto.append(
                        "\nOrientação de análise: observar possíveis "
                                + "padrões de preocupação antecipada, mudanças "
                                + "no sono e diferenças entre os registros do "
                                + "dia anterior e do dia da atividade. Não "
                                + "presumir que a atividade causou os sentimentos.\n");
            }
        }

        if (!encontrouAtividade) {
            contexto.append(
                    "\nNão foram encontradas atividades acadêmicas "
                            + "programadas no período.");
        }

        return contexto.toString();
    }

    @Override
    public String formatarAvaliacoes(
            LocalDate dia,
            List<? extends Avaliacao> avaliacoes) {

        StringBuilder resultado = new StringBuilder();

        List<AvaliacaoEstudante> avaliacoesDoDia =
                avaliacoes.stream()
                        .filter(AvaliacaoEstudante.class::isInstance)
                        .map(AvaliacaoEstudante.class::cast)
                        .filter(a -> a.getDataRegistro().equals(dia))
                        .toList();

        if (avaliacoesDoDia.isEmpty()) {
            return "Avaliação emocional: não registrada.\n";
        }

        for (AvaliacaoEstudante avaliacao : avaliacoesDoDia) {
            resultado.append("Avaliação emocional:\n");
            resultado.append("- Nota do dia: ")
                    .append(avaliacao.getAvaliacaoDia())
                    .append("\n");

            resultado.append("- Sentimentos:\n");

            List<Sentimento> sentimentos =
                    avaliacao.getSentimentos();

            if (sentimentos == null || sentimentos.isEmpty()) {
                resultado.append("  Nenhum sentimento registrado.\n");
            } else {
                for (Sentimento sentimento : sentimentos) {
                    resultado.append("  - ")
                            .append(sentimento.getSentimento())
                            .append(" (intensidade: ")
                            .append(sentimento.getIntensidade())
                            .append("/5)\n");
                }
            }

            resultado.append("- Gatilhos:\n");

            if (avaliacao.getGatilhos() == null
                    || avaliacao.getGatilhos().isEmpty()) {
                resultado.append("  Nenhum gatilho registrado.\n");
            } else {
                avaliacao.getGatilhos().forEach(gatilho ->
                        resultado.append("  - ")
                                .append(gatilho)
                                .append("\n"));
            }

            if (avaliacao.getTextoLivre() != null
                    && !avaliacao.getTextoLivre().isBlank()) {
                resultado.append("- Texto livre: ")
                        .append(avaliacao.getTextoLivre())
                        .append("\n");
            }
        }

        return resultado.toString();
    }
}

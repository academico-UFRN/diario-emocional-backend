
package diario_emocional.ufrn.instancia_musculacao.strategy;

import diario_emocional.ufrn.framework.entity.AtividadeObrigatoria;
import diario_emocional.ufrn.framework.entity.Avaliacao;
import diario_emocional.ufrn.framework.entity.RelatoDia;
import diario_emocional.ufrn.framework.entity.RelatoHigieneSono;
import diario_emocional.ufrn.framework.strategy.AnaliseContextoStrategy;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class AnaliseMusculacaoStrategy
        extends AnaliseContextoStrategy {

        private static final List<String> PALAVRAS_TREINO =
                List.of(
                        "treino",
                        "musculacao",
                        "exercicio",
                        "academia"
                );

        @Override
        public String analisar(
            List<AtividadeObrigatoria> atividades,
            List<RelatoDia> relatos,
            List<RelatoHigieneSono> relatosSono,
            List<? extends Avaliacao> avaliacoes,
            LocalDate data) {

        StringBuilder contexto = new StringBuilder();

        contexto.append("ANÁLISE DA ROTINA DE TREINAMENTO\n");
        contexto.append(
                "Objetivo: relacionar os treinos aos registros "
                        + "do dia seguinte para observar recuperação "
                        + "e benefícios percebidos.\n");

        boolean encontrouTreino = false;

        LocalDate inicio = data.minusDays(6);

        for (LocalDate dia = inicio;
             !dia.isAfter(data);
             dia = dia.plusDays(1)) {

            List<AtividadeObrigatoria> treinos =
                    encontrarAtividadesDoDia(
                            atividades, dia, PALAVRAS_TREINO);

            for (AtividadeObrigatoria treino : treinos) {
                encontrouTreino = true;

                LocalDate diaSeguinte = dia.plusDays(1);

                boolean temTreinoSeguinte =
                        existeAtividadeNoDia(
                                atividades, diaSeguinte, PALAVRAS_TREINO);

                contexto.append("\n================================\n");
                contexto.append("Data do treino: ")
                        .append(dia).append("\n");
                contexto.append("Atividade: ")
                        .append(treino.getTitulo()).append("\n");
                contexto.append("Horário: ")
                        .append(treino.getHoraInicio())
                        .append(" - ")
                        .append(treino.getHoraFim())
                        .append("\n");

                contexto.append("Treino programado no dia seguinte: ")
                        .append(temTreinoSeguinte ? "Sim" : "Não")
                        .append("\n");

                contexto.append("\n--- DIA DO TREINO ---\n");
                contexto.append(formatarRegistrosDia(
                        dia, relatos, relatosSono));

                contexto.append("\n--- DIA POSTERIOR AO TREINO ---\n");
                contexto.append(formatarRegistrosDia(
                        diaSeguinte, relatos, relatosSono));

                contexto.append(
                        "\nOrientação de análise: comparar os registros "
                                + "do dia do treino com os do dia seguinte. "
                                + "Observar mudanças na disposição, qualidade "
                                + "e duração do sono e relatos de bem-estar "
                                + "ou desconforto. Considerar se existe outro "
                                + "treino programado. Não presumir que o treino "
                                + "causou uma mudança nem que todo treino "
                                + "produz benefícios imediatos.\n");
            }
        }

        if (!encontrouTreino) {
            contexto.append(
                    "\nNão foram encontrados treinos programados "
                            + "no período.");
        }

        return contexto.toString();
    }
    }


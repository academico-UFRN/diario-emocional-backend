
package diario_emocional.ufrn.instancia_profissionais_saude.strategy;

import diario_emocional.ufrn.framework.entity.AtividadeObrigatoria;
import diario_emocional.ufrn.framework.entity.Avaliacao;
import diario_emocional.ufrn.framework.entity.RelatoDia;
import diario_emocional.ufrn.framework.entity.RelatoHigieneSono;
import diario_emocional.ufrn.framework.strategy.AnaliseContextoStrategy;
import diario_emocional.ufrn.instancia_profissionais_saude.entity.AvaliacaoProfissionalSaude;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class AnaliseProfissionalSaudeStrategy
        extends AnaliseContextoStrategy
{

    private static final List<String> PALAVRAS_JORNADA =
            List.of(
                    "plantao",
                    "turno",
                    "jornada",
                    "atendimento",
                    "trabalho"
            );

    @Override
    public String analisar(
            List<AtividadeObrigatoria> atividades,
            List<RelatoDia> relatos,
            List<RelatoHigieneSono> relatosSono,
            List<? extends Avaliacao> avaliacoes,
            LocalDate data) {

        StringBuilder contexto = new StringBuilder();

        contexto.append("ANÁLISE DA ROTINA PROFISSIONAL DE SAÚDE\n");
        contexto.append(
                "Objetivo: relacionar jornadas profissionais, "
                        + "sono, relatos e oportunidades de descanso.\n");

        boolean encontrouJornada = false;

        LocalDate inicio = data.minusDays(6);

        for (LocalDate dia = inicio;
             !dia.isAfter(data);
             dia = dia.plusDays(1)) {

            List<AtividadeObrigatoria> jornadas =
                    encontrarAtividadesDoDia(
                            atividades, dia, PALAVRAS_JORNADA);

            for (AtividadeObrigatoria jornada : jornadas) {
                encontrouJornada = true;

                LocalDate diaAnterior = dia.minusDays(1);
                LocalDate diaSeguinte = dia.plusDays(1);

                boolean jornadaAnterior =
                        existeAtividadeNoDia(
                                atividades, diaAnterior, PALAVRAS_JORNADA);

                boolean jornadaSeguinte =
                        existeAtividadeNoDia(
                                atividades, diaSeguinte, PALAVRAS_JORNADA);

                contexto.append("\n================================\n");
                contexto.append("Data da jornada: ")
                        .append(dia).append("\n");
                contexto.append("Atividade: ")
                        .append(jornada.getTitulo()).append("\n");
                contexto.append("Horário: ")
                        .append(jornada.getHoraInicio())
                        .append(" - ")
                        .append(jornada.getHoraFim())
                        .append("\n");

                contexto.append("Jornada em fim de semana: ")
                        .append(ehFimDeSemana(dia) ? "Sim" : "Não")
                        .append("\n");

                contexto.append("Jornada programada no dia anterior: ")
                        .append(jornadaAnterior ? "Sim" : "Não")
                        .append("\n");

                contexto.append("Jornada programada no dia seguinte: ")
                        .append(jornadaSeguinte ? "Sim" : "Não")
                        .append("\n");

                contexto.append("\n--- DIA ANTERIOR À JORNADA ---\n");
                contexto.append(formatarRegistrosDia(
                        diaAnterior, relatos, relatosSono));
                contexto.append(formatarAvaliacoes(
                        diaAnterior, avaliacoes));

                contexto.append("\n--- DIA DA JORNADA ---\n");
                contexto.append(formatarRegistrosDia(
                        dia, relatos, relatosSono));
                contexto.append(formatarAvaliacoes(dia, avaliacoes));

                contexto.append("\n--- DIA POSTERIOR À JORNADA ---\n");
                contexto.append(formatarRegistrosDia(
                        diaSeguinte, relatos, relatosSono));
                contexto.append(formatarAvaliacoes(
                        diaSeguinte, avaliacoes));

                contexto.append(
                        "\nOrientação de análise: observar possíveis "
                                + "padrões de cansaço, alterações do sono e "
                                + "disposição nos dias próximos à jornada. "
                                + "Considerar se o trabalho ocorre no fim de "
                                + "semana e se há jornadas consecutivas. "
                                + "Não presumir que todo fim de semana seja "
                                + "um dia de descanso do profissional.\n");
            }
        }

        if (!encontrouJornada) {
            contexto.append(
                    "\nNão foram encontradas jornadas profissionais "
                            + "programadas no período.");
        }

        return contexto.toString();
    }

    @Override
    public String formatarAvaliacoes(
            LocalDate dia,
            List<? extends Avaliacao> avaliacoes) {

        List<AvaliacaoProfissionalSaude> avaliacoesDoDia =
                avaliacoes.stream()
                        .filter(AvaliacaoProfissionalSaude.class::isInstance)
                        .map(AvaliacaoProfissionalSaude.class::cast)
                        .filter(avaliacao ->
                                avaliacao.getDataRegistro().equals(dia))
                        .toList();

        if (avaliacoesDoDia.isEmpty()) {
            return "Avaliação emocional: não registrada.\n";
        }

        StringBuilder resultado = new StringBuilder();

        for (AvaliacaoProfissionalSaude avaliacao : avaliacoesDoDia) {
            resultado.append("Avaliação emocional:\n")
                    .append("- Nota do dia: ")
                    .append(avaliacao.getAvaliacaoDia())
                    .append("\n- Duração do plantão: ")
                    .append(avaliacao.getTempoPlantaoHoras())
                    .append(" horas\n- Pacientes atendidos: ")
                    .append(avaliacao.getPacientesAtendidos())
                    .append("\n- Nível de estresse: ")
                    .append(avaliacao.getNivelEstresse())
                    .append("\n- Nível de satisfação no trabalho: ")
                    .append(avaliacao.getNivelSatisfacaoTrabalho())
                    .append("\n");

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

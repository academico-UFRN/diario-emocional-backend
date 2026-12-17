package diario_emocional.ufrn.framework.strategy;

import diario_emocional.ufrn.framework.entity.AtividadeObrigatoria;
import diario_emocional.ufrn.framework.entity.Avaliacao;
import diario_emocional.ufrn.framework.entity.RelatoDia;
import diario_emocional.ufrn.framework.entity.RelatoHigieneSono;
import diario_emocional.ufrn.framework.enums.DiaSemana;

import java.text.Normalizer;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public abstract class AnaliseContextoStrategy {

    public abstract String analisar(
            List<AtividadeObrigatoria> atividades,
            List<RelatoDia> relatos,
            List<RelatoHigieneSono> relatosSono,
            List<? extends Avaliacao> avaliacoes,
            LocalDate data
    );

    public abstract String formatarAvaliacoes(
            LocalDate dia,
            List<? extends Avaliacao> avaliacoes
    );

    protected final <T extends Avaliacao> List<T> filtrarAvaliacoesDoDia(
            LocalDate dia,
            List<? extends Avaliacao> avaliacoes,
            Class<T> tipo
    ) {
        return avaliacoes.stream()
                .filter(tipo::isInstance)
                .map(tipo::cast)
                .filter(avaliacao -> dia.equals(avaliacao.getDataRegistro()))
                .toList();
    }

    protected List<AtividadeObrigatoria> encontrarAtividadesDoDia(
            List<AtividadeObrigatoria> atividades,
            LocalDate dia,
            List<String> palavrasChave) {

        DiaSemana diaSemana = converterDiaSemana(dia);

        return atividades.stream()
                .filter(Objects::nonNull)
                .filter(a -> Boolean.TRUE.equals(a.getAtivo()))
                .filter(a -> a.getTitulo() != null)
                .filter(a -> a.getDiasDaSemana() != null
                        && a.getDiasDaSemana().contains(diaSemana))
                .filter(a -> tituloContemPalavra(
                        a.getTitulo(), palavrasChave))
                .toList();
    }

    protected boolean existeAtividadeNoDia(
            List<AtividadeObrigatoria> atividades,
            LocalDate dia,
            List<String> palavrasChave) {

        return !encontrarAtividadesDoDia(
                atividades, dia, palavrasChave).isEmpty();
    }

    private boolean tituloContemPalavra(
            String titulo,
            List<String> palavrasChave) {

        String tituloNormalizado = normalizar(titulo);

        return palavrasChave.stream()
                .map(this::normalizar)
                .anyMatch(tituloNormalizado::contains);
    }

    protected String normalizar(String texto) {
        return Normalizer.normalize(
                        texto.toLowerCase(Locale.ROOT),
                        Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }

    protected DiaSemana converterDiaSemana(LocalDate data) {
        return switch (data.getDayOfWeek()) {
            case MONDAY -> DiaSemana.SEGUNDA;
            case TUESDAY -> DiaSemana.TERCA;
            case WEDNESDAY -> DiaSemana.QUARTA;
            case THURSDAY -> DiaSemana.QUINTA;
            case FRIDAY -> DiaSemana.SEXTA;
            case SATURDAY -> DiaSemana.SABADO;
            case SUNDAY -> DiaSemana.DOMINGO;
        };
    }

    protected String formatarRegistrosDia(
            LocalDate dia,
            List<RelatoDia> relatos,
            List<RelatoHigieneSono> relatosSono) {

        StringBuilder resultado = new StringBuilder();

        resultado.append("\nData analisada: ")
                .append(dia).append("\n");

        List<RelatoDia> relatosDoDia = relatos.stream()
                .filter(r -> r.getDataRegistro().equals(dia))
                .toList();

        if (relatosDoDia.isEmpty()) {
            resultado.append("Relato do dia: não registrado.\n");
        } else {
            resultado.append("Relatos do dia:\n");

            relatosDoDia.forEach(relato -> {
                resultado.append("- Título: ")
                        .append(relato.getTitulo())
                        .append("\n- Conteúdo: ")
                        .append(relato.getConteudoHtml())
                        .append("\n");
            });
        }

        List<RelatoHigieneSono> sonoDoDia = relatosSono.stream()
                .filter(s -> s.getDataRegistro().equals(dia))
                .toList();

        if (sonoDoDia.isEmpty()) {
            resultado.append("Higiene do sono: não registrada.\n");
        } else {
            resultado.append("Higiene do sono:\n");

            sonoDoDia.forEach(sono -> {
                resultado.append("- Duração: ")
                        .append(formatarDuracao(
                                sono.getDuracaoSonoMinutos()))
                        .append("\n- Qualidade: ")
                        .append(sono.getQualidadeSono())
                        .append("\n- Disposição: ")
                        .append(sono.getNivelDisposicao())
                        .append("\n- Usou celular: ")
                        .append(sono.isUsouCelular() ? "Sim" : "Não")
                        .append("\n- Teve pesadelos: ")
                        .append(sono.isTevePesadelos() ? "Sim" : "Não")
                        .append("\n");

                if (sono.getComentarioSonhos() != null
                        && !sono.getComentarioSonhos().isBlank()) {
                    resultado.append("- Comentário sobre sonhos: ")
                            .append(sono.getComentarioSonhos())
                            .append("\n");
                }
            });
        }

        return resultado.toString();
    }

    private String formatarDuracao(long minutos) {
        long horas = minutos / 60;
        long minutosRestantes = minutos % 60;

        return horas + "h " + minutosRestantes + "min";
    }

    protected boolean ehFimDeSemana(LocalDate dia) {
        DayOfWeek diaSemana = dia.getDayOfWeek();

        return diaSemana == DayOfWeek.SATURDAY
                || diaSemana == DayOfWeek.SUNDAY;
    }
}

package diario_emocional.ufrn.instancia_profissionais_saude.dto;

public record AvaliacaoProfissionalSaudeRequestDTO(
        Integer avaliacaoDia,
        Integer tempoPlantaoHoras,
        Integer pacientesAtendidos,
        Integer nivelEstresse,
        Integer nivelSatisfacaoTrabalho,
        String textoLivre
) {}

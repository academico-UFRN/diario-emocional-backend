package diario_emocional.ufrn.instancia_profissionais_saude.dto;

import java.time.LocalDate;

public record AvaliacaoProfissionalSaudeResponseDTO(
        Long id,
        LocalDate dataRegistro,
        Long usuarioId,
        Integer avaliacaoDia,
        Integer tempoPlantaoHoras,
        Integer pacientesAtendidos,
        Integer nivelEstresse,
        Integer nivelSatisfacaoTrabalho,
        String textoLivre
) {}

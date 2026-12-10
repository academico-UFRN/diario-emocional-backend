package diario_emocional.ufrn.instancia_musculacao.dto;

import diario_emocional.ufrn.instancia_musculacao.enums.IntensidadeTreino;

import java.time.LocalDate;
import java.util.List;

public record AvaliacaoMusculacaoResponseDTO(
        Long id,
        LocalDate dataRegistro,
        Long usuarioId,
        Integer avaliacaoDia,
        Integer tempoTreinoMinutos,
        IntensidadeTreino intensidadeTreino,
        List<String> motivadores,
        Integer disposicaoPosTreino,
        Integer qualidadeAlimentacao,
        String textoLivre
) {}

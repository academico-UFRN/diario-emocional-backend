package diario_emocional.ufrn.framework.dto.IA;

import diario_emocional.ufrn.framework.enums.Instancia;

import java.util.List;
import java.util.UUID;

public record ChatResponseDTO(
        UUID id,
        String titulo,
        String modelo,
        Instancia instancia,
        List<MensagemResponseDTO> mensagens,
        String pergunta,
        Boolean concluiu
) {
}
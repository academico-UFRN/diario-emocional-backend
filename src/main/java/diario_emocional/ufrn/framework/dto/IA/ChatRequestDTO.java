package diario_emocional.ufrn.framework.dto.IA;

import diario_emocional.ufrn.framework.enums.Instancia;

public record ChatRequestDTO(
        String mensagem,
        Instancia instancia
) {
}

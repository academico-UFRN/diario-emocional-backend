package diario_emocional.ufrn.instancia_profissionais_saude.controller;

import diario_emocional.ufrn.framework.controller.AvaliacaoController;
import diario_emocional.ufrn.instancia_profissionais_saude.dto.AvaliacaoProfissionalSaudeRequestDTO;
import diario_emocional.ufrn.instancia_profissionais_saude.dto.AvaliacaoProfissionalSaudeResponseDTO;
import diario_emocional.ufrn.instancia_profissionais_saude.entity.AvaliacaoProfissionalSaude;
import diario_emocional.ufrn.instancia_profissionais_saude.service.AvaliacaoProfissionalSaudeService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/avaliacoes/profissional-saude")
public class AvaliacaoProfissionalSaudeController extends AvaliacaoController<
        AvaliacaoProfissionalSaude,
        AvaliacaoProfissionalSaudeRequestDTO,
        AvaliacaoProfissionalSaudeResponseDTO> {

    public AvaliacaoProfissionalSaudeController(AvaliacaoProfissionalSaudeService avaliacaoProfissionalSaudeService) {
        super(avaliacaoProfissionalSaudeService);
    }
}

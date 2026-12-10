package diario_emocional.ufrn.instancia_estudantes.controller;

import diario_emocional.ufrn.framework.controller.AvaliacaoController;
import diario_emocional.ufrn.instancia_estudantes.dto.AvaliacaoEstudanteRequestDTO;
import diario_emocional.ufrn.instancia_estudantes.dto.AvaliacaoEstudanteResponseDTO;
import diario_emocional.ufrn.instancia_estudantes.entity.AvaliacaoEstudante;
import diario_emocional.ufrn.instancia_estudantes.service.AvaliacaoEstudanteService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/avaliar-sentimentos")
public class AvaliacaoEstudanteController
        extends AvaliacaoController<AvaliacaoEstudante, AvaliacaoEstudanteRequestDTO, AvaliacaoEstudanteResponseDTO> {

    public AvaliacaoEstudanteController(AvaliacaoEstudanteService avaliacaoEstudanteService) {
        super(avaliacaoEstudanteService);
    }
}

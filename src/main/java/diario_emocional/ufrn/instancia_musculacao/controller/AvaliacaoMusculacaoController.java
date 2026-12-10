package diario_emocional.ufrn.instancia_musculacao.controller;

import diario_emocional.ufrn.framework.controller.AvaliacaoController;
import diario_emocional.ufrn.instancia_musculacao.dto.AvaliacaoMusculacaoRequestDTO;
import diario_emocional.ufrn.instancia_musculacao.dto.AvaliacaoMusculacaoResponseDTO;
import diario_emocional.ufrn.instancia_musculacao.entity.AvaliacaoMusculacao;
import diario_emocional.ufrn.instancia_musculacao.service.AvaliacaoMusculacaoService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/avaliacoes/musculacao")
public class AvaliacaoMusculacaoController extends AvaliacaoController<
        AvaliacaoMusculacao,
        AvaliacaoMusculacaoRequestDTO,
        AvaliacaoMusculacaoResponseDTO> {

    public AvaliacaoMusculacaoController(AvaliacaoMusculacaoService avaliacaoMusculacaoService) {
        super(avaliacaoMusculacaoService);
    }
}

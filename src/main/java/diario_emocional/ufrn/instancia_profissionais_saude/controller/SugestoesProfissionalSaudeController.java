package diario_emocional.ufrn.instancia_profissionais_saude.controller;

import diario_emocional.ufrn.framework.entity.Solicitacao;
import diario_emocional.ufrn.instancia_profissionais_saude.service.SugestoesProfissionalSaudeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/sugestoes-profissional-saude")
public class SugestoesProfissionalSaudeController {

    private final SugestoesProfissionalSaudeService sugestoesProfissionalSaudeService;

    public SugestoesProfissionalSaudeController(
            SugestoesProfissionalSaudeService sugestoesProfissionalSaudeService
    ) {
        this.sugestoesProfissionalSaudeService =
                sugestoesProfissionalSaudeService;
    }

    @PostMapping("/{usuarioId}")
    public ResponseEntity<Solicitacao> gerar(@PathVariable Long usuarioId)
            throws IOException, InterruptedException {
        Solicitacao solicitacao =
                sugestoesProfissionalSaudeService.criarSolicitacao(
                        usuarioId, LocalDate.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(solicitacao);
    }

    @GetMapping("/{usuarioId}")
    public ResponseEntity<List<Solicitacao>> listar(
            @PathVariable Long usuarioId
    ) {
        return ResponseEntity.ok(
                sugestoesProfissionalSaudeService
                        .buscarVariasSolicitacoes(usuarioId));
    }

    @GetMapping("/{usuarioId}/{sugestaoId}")
    public ResponseEntity<Solicitacao> buscar(
            @PathVariable Long usuarioId,
            @PathVariable Long sugestaoId
    ) {
        return ResponseEntity.ok(
                sugestoesProfissionalSaudeService
                        .buscarSolicitacaoEspecifica(usuarioId, sugestaoId));
    }
}

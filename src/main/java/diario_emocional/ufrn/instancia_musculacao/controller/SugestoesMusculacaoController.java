package diario_emocional.ufrn.instancia_musculacao.controller;

import diario_emocional.ufrn.framework.entity.Solicitacao;
import diario_emocional.ufrn.instancia_musculacao.service.SugestoesMusculacaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/sugestoes-musculacao")
public class SugestoesMusculacaoController {

    private final SugestoesMusculacaoService sugestoesMusculacaoService;

    public SugestoesMusculacaoController(
            SugestoesMusculacaoService sugestoesMusculacaoService
    ) {
        this.sugestoesMusculacaoService = sugestoesMusculacaoService;
    }

    @PostMapping("/{usuarioId}")
    public ResponseEntity<Solicitacao> gerar(@PathVariable Long usuarioId)
            throws IOException, InterruptedException {
        Solicitacao solicitacao =
                sugestoesMusculacaoService.criarSolicitacao(
                        usuarioId, LocalDate.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(solicitacao);
    }

    @GetMapping("/{usuarioId}")
    public ResponseEntity<List<Solicitacao>> listar(
            @PathVariable Long usuarioId
    ) {
        return ResponseEntity.ok(
                sugestoesMusculacaoService.buscarVariasSolicitacoes(usuarioId));
    }

    @GetMapping("/{usuarioId}/{sugestaoId}")
    public ResponseEntity<Solicitacao> buscar(
            @PathVariable Long usuarioId,
            @PathVariable Long sugestaoId
    ) {
        return ResponseEntity.ok(
                sugestoesMusculacaoService.buscarSolicitacaoEspecifica(
                        usuarioId, sugestaoId));
    }
}

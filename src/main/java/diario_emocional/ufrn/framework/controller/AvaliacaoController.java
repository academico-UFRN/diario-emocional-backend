package diario_emocional.ufrn.framework.controller;

import diario_emocional.ufrn.framework.entity.Avaliacao;
import diario_emocional.ufrn.framework.service.AvaliacaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

public abstract class AvaliacaoController<T extends Avaliacao, RequestDTO, ResponseDTO> {

    protected final AvaliacaoService<T, RequestDTO, ResponseDTO> avaliacaoService;

    protected AvaliacaoController(AvaliacaoService<T, RequestDTO, ResponseDTO> avaliacaoService) {
        this.avaliacaoService = avaliacaoService;
    }

    @PostMapping("/{usuarioId}")
    public ResponseEntity<ResponseDTO> criar(
            @PathVariable Long usuarioId,
            @RequestBody RequestDTO dto
    ) {
        ResponseDTO avaliacao = this.avaliacaoService.criar(usuarioId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(avaliacao);
    }

    @GetMapping("/{usuarioId}")
    public ResponseEntity<List<ResponseDTO>> listar(@PathVariable Long usuarioId) {
        List<ResponseDTO> avaliacoes = this.avaliacaoService.listar(usuarioId);
        return ResponseEntity.status(HttpStatus.OK).body(avaliacoes);
    }

    @GetMapping("/{usuarioId}/{id}")
    public ResponseEntity<ResponseDTO> buscarPorId(
            @PathVariable Long usuarioId,
            @PathVariable Long id
    ) {
        ResponseDTO avaliacao = this.avaliacaoService.get(usuarioId, id);
        return ResponseEntity.status(HttpStatus.OK).body(avaliacao);
    }

    @DeleteMapping("/{usuarioId}/{id}")
    public ResponseEntity<Void> deletar(
            @PathVariable Long usuarioId,
            @PathVariable Long id
    ) {
        this.avaliacaoService.deletar(id, usuarioId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PutMapping("/{usuarioId}/{id}")
    public ResponseEntity<ResponseDTO> editar(
            @PathVariable Long usuarioId,
            @PathVariable Long id,
            @RequestBody RequestDTO dto
    ) {
        ResponseDTO avaliacao = this.avaliacaoService.editar(dto, usuarioId, id);
        return ResponseEntity.status(HttpStatus.OK).body(avaliacao);
    }
}

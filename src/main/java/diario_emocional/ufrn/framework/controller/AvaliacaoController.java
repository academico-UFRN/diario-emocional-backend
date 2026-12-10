package diario_emocional.ufrn.framework.controller;

import diario_emocional.ufrn.framework.entity.Avaliacao;
import diario_emocional.ufrn.framework.service.AvaliacaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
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

    @GetMapping("/{usuarioId}/{dataRegistro}")
    public ResponseEntity<ResponseDTO> buscarPorData(
            @PathVariable Long usuarioId,
            @PathVariable LocalDate dataRegistro
    ) {
        ResponseDTO avaliacao = this.avaliacaoService.get(usuarioId, dataRegistro);
        return ResponseEntity.status(HttpStatus.OK).body(avaliacao);
    }

    @DeleteMapping("/{usuarioId}/{dataRegistro}")
    public ResponseEntity<Void> deletar(
            @PathVariable Long usuarioId,
            @PathVariable LocalDate dataRegistro
    ) {
        this.avaliacaoService.deletar(dataRegistro, usuarioId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PutMapping("/{usuarioId}/{dataRegistro}")
    public ResponseEntity<ResponseDTO> editar(
            @PathVariable Long usuarioId,
            @PathVariable LocalDate dataRegistro,
            @RequestBody RequestDTO dto
    ) {
        ResponseDTO avaliacao = this.avaliacaoService.editar(dto, usuarioId, dataRegistro);
        return ResponseEntity.status(HttpStatus.OK).body(avaliacao);
    }
}

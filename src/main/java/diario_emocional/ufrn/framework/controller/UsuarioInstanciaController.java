package diario_emocional.ufrn.framework.controller;

import diario_emocional.ufrn.framework.dto.UsuarioInstanciaRequestDTO;
import diario_emocional.ufrn.framework.service.UsuarioInstanciaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuario")
public class UsuarioInstanciaController {

    private final UsuarioInstanciaService usuarioInstanciaService;

    public UsuarioInstanciaController(
            UsuarioInstanciaService usuarioInstanciaService
    ) {
        this.usuarioInstanciaService = usuarioInstanciaService;
    }

    @PostMapping("/{usuarioId}/instancia")
    public ResponseEntity<Void> registrar(
            @PathVariable Long usuarioId,
            @RequestBody UsuarioInstanciaRequestDTO dto
    ) {
        usuarioInstanciaService.registrar(usuarioId, dto.instancia());
        return ResponseEntity.noContent().build();
    }
}

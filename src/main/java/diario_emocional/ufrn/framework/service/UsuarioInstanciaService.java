package diario_emocional.ufrn.framework.service;

import diario_emocional.ufrn.framework.entity.Usuario;
import diario_emocional.ufrn.framework.entity.UsuarioInstancia;
import diario_emocional.ufrn.framework.enums.Instancia;
import diario_emocional.ufrn.framework.exception.ResourceNotFoundException;
import diario_emocional.ufrn.framework.repository.UsuarioInstanciaRepository;
import diario_emocional.ufrn.framework.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class UsuarioInstanciaService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioInstanciaRepository usuarioInstanciaRepository;

    public UsuarioInstanciaService(
            UsuarioRepository usuarioRepository,
            UsuarioInstanciaRepository usuarioInstanciaRepository
    ) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioInstanciaRepository = usuarioInstanciaRepository;
    }

    @Transactional
    public void registrar(Long usuarioId, Instancia instancia) {
        if (instancia == null) {
            throw new IllegalArgumentException(
                    "A instância deve ser informada.");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuário não encontrado com o ID: " + usuarioId));

        UsuarioInstancia usuarioInstancia =
                usuarioInstanciaRepository.findByUsuario(usuario)
                        .orElse(new UsuarioInstancia(usuario, instancia));

        usuarioInstancia.setInstancia(instancia);
        usuarioInstanciaRepository.save(usuarioInstancia);
    }
}

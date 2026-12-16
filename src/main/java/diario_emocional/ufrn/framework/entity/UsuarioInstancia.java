package diario_emocional.ufrn.framework.entity;

import diario_emocional.ufrn.framework.enums.Instancia;
import jakarta.persistence.*;

@Entity
@Table(
        name = "usuario_instancia",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_usuario_instancia_usuario",
                columnNames = "usuario_id"
        )
)
public class UsuarioInstancia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "instancia", nullable = false, length = 30)
    private Instancia instancia;

    protected UsuarioInstancia() {
    }

    public UsuarioInstancia(Usuario usuario, Instancia instancia) {
        this.usuario = usuario;
        this.instancia = instancia;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Instancia getInstancia() {
        return instancia;
    }

    public void setInstancia(Instancia instancia) {
        this.instancia = instancia;
    }
}

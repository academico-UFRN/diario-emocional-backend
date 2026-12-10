package diario_emocional.ufrn.instancia_musculacao.entity;

import diario_emocional.ufrn.framework.entity.Avaliacao;
import diario_emocional.ufrn.instancia_musculacao.enums.IntensidadeTreino;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "avaliacao_musculacao")
public class AvaliacaoMusculacao extends Avaliacao {

    @Column(name = "tempo_treino_minutos", nullable = false)
    private Integer tempoTreinoMinutos;

    @Enumerated(EnumType.STRING)
    @Column(name = "intensidade_treino", nullable = false, length = 20)
    private IntensidadeTreino intensidadeTreino;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "avaliacao_musculacao_motivadores",
            joinColumns = @JoinColumn(name = "data_registro")
    )
    @OnDelete(action = OnDeleteAction.CASCADE)
    @Column(name = "motivador")
    private List<String> motivadores = new ArrayList<>();

    @Column(name = "disposicao_pos_treino", nullable = false)
    private Integer disposicaoPosTreino;

    @Column(name = "qualidade_alimentacao", nullable = false)
    private Integer qualidadeAlimentacao;

    public AvaliacaoMusculacao() {
        super();
    }

    public AvaliacaoMusculacao(
            Integer avaliacaoDia,
            String textoLivre,
            Integer tempoTreinoMinutos,
            IntensidadeTreino intensidadeTreino,
            List<String> motivadores,
            Integer disposicaoPosTreino,
            Integer qualidadeAlimentacao
    ) {
        super(avaliacaoDia, textoLivre);
        this.tempoTreinoMinutos = tempoTreinoMinutos;
        this.intensidadeTreino = intensidadeTreino;
        this.motivadores = (motivadores != null) ? new ArrayList<>(motivadores) : new ArrayList<>();
        this.disposicaoPosTreino = disposicaoPosTreino;
        this.qualidadeAlimentacao = qualidadeAlimentacao;
    }

    public Integer getTempoTreinoMinutos() {
        return tempoTreinoMinutos;
    }

    public void setTempoTreinoMinutos(Integer tempoTreinoMinutos) {
        this.tempoTreinoMinutos = tempoTreinoMinutos;
    }

    public IntensidadeTreino getIntensidadeTreino() {
        return intensidadeTreino;
    }

    public void setIntensidadeTreino(IntensidadeTreino intensidadeTreino) {
        this.intensidadeTreino = intensidadeTreino;
    }

    public List<String> getMotivadores() {
        return motivadores;
    }

    public void setMotivadores(List<String> motivadores) {
        this.motivadores = (motivadores != null) ? new ArrayList<>(motivadores) : new ArrayList<>();
    }

    public Integer getDisposicaoPosTreino() {
        return disposicaoPosTreino;
    }

    public void setDisposicaoPosTreino(Integer disposicaoPosTreino) {
        this.disposicaoPosTreino = disposicaoPosTreino;
    }

    public Integer getQualidadeAlimentacao() {
        return qualidadeAlimentacao;
    }

    public void setQualidadeAlimentacao(Integer qualidadeAlimentacao) {
        this.qualidadeAlimentacao = qualidadeAlimentacao;
    }
}

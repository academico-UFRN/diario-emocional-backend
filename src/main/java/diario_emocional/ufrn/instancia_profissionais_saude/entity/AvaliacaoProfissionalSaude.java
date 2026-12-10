package diario_emocional.ufrn.instancia_profissionais_saude.entity;

import diario_emocional.ufrn.framework.entity.Avaliacao;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "avaliacao_profissional_saude")
public class AvaliacaoProfissionalSaude extends Avaliacao {

    @Column(name = "tempo_plantao_horas", nullable = false)
    private Integer tempoPlantaoHoras;

    @Column(name = "pacientes_atendidos", nullable = false)
    private Integer pacientesAtendidos;

    @Column(name = "nivel_estresse", nullable = false)
    private Integer nivelEstresse;

    @Column(name = "nivel_satisfacao_trabalho", nullable = false)
    private Integer nivelSatisfacaoTrabalho;

    public AvaliacaoProfissionalSaude() {
        super();
    }

    public AvaliacaoProfissionalSaude(
            Integer avaliacaoDia,
            String textoLivre,
            Integer tempoPlantaoHoras,
            Integer pacientesAtendidos,
            Integer nivelEstresse,
            Integer nivelSatisfacaoTrabalho
    ) {
        super(avaliacaoDia, textoLivre);
        this.tempoPlantaoHoras = tempoPlantaoHoras;
        this.pacientesAtendidos = pacientesAtendidos;
        this.nivelEstresse = nivelEstresse;
        this.nivelSatisfacaoTrabalho = nivelSatisfacaoTrabalho;
    }

    public Integer getTempoPlantaoHoras() {
        return tempoPlantaoHoras;
    }

    public void setTempoPlantaoHoras(Integer tempoPlantaoHoras) {
        this.tempoPlantaoHoras = tempoPlantaoHoras;
    }

    public Integer getPacientesAtendidos() {
        return pacientesAtendidos;
    }

    public void setPacientesAtendidos(Integer pacientesAtendidos) {
        this.pacientesAtendidos = pacientesAtendidos;
    }

    public Integer getNivelEstresse() {
        return nivelEstresse;
    }

    public void setNivelEstresse(Integer nivelEstresse) {
        this.nivelEstresse = nivelEstresse;
    }

    public Integer getNivelSatisfacaoTrabalho() {
        return nivelSatisfacaoTrabalho;
    }

    public void setNivelSatisfacaoTrabalho(Integer nivelSatisfacaoTrabalho) {
        this.nivelSatisfacaoTrabalho = nivelSatisfacaoTrabalho;
    }
}

package br.com.iluminacaopublica.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tb_auditoria_log", indexes = {
        @Index(name = "idx_auditoria_entidade", columnList = "entidade, entidade_id"),
        @Index(name = "idx_auditoria_data", columnList = "data_hora")
})
public class AuditoriaLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String acao;

    @Column(nullable = false, length = 50)
    private String entidade;

    @Column(name = "entidade_id", nullable = false)
    private Long entidadeId;

    @Column(length = 80)
    private String usuarioResponsavel;

    @Column(length = 50)
    private String matriculaResponsavel;

    @Column(length = 30)
    private String statusAnterior;

    @Column(length = 30)
    private String statusNovo;

    @Column(length = 600)
    private String descricao;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora = LocalDateTime.now();

    public AuditoriaLog() {}

    public AuditoriaLog(String acao, String entidade, Long entidadeId, String usuarioResponsavel,
                        String matriculaResponsavel, String statusAnterior, String statusNovo, String descricao) {
        this.acao = acao;
        this.entidade = entidade;
        this.entidadeId = entidadeId;
        this.usuarioResponsavel = usuarioResponsavel;
        this.matriculaResponsavel = matriculaResponsavel;
        this.statusAnterior = statusAnterior;
        this.statusNovo = statusNovo;
        this.descricao = descricao;
    }

    @PrePersist
    public void prePersist() {
        if (dataHora == null) {
            dataHora = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAcao() { return acao; }
    public void setAcao(String acao) { this.acao = acao; }

    public String getEntidade() { return entidade; }
    public void setEntidade(String entidade) { this.entidade = entidade; }

    public Long getEntidadeId() { return entidadeId; }
    public void setEntidadeId(Long entidadeId) { this.entidadeId = entidadeId; }

    public String getUsuarioResponsavel() { return usuarioResponsavel; }
    public void setUsuarioResponsavel(String usuarioResponsavel) { this.usuarioResponsavel = usuarioResponsavel; }

    public String getMatriculaResponsavel() { return matriculaResponsavel; }
    public void setMatriculaResponsavel(String matriculaResponsavel) { this.matriculaResponsavel = matriculaResponsavel; }

    public String getStatusAnterior() { return statusAnterior; }
    public void setStatusAnterior(String statusAnterior) { this.statusAnterior = statusAnterior; }

    public String getStatusNovo() { return statusNovo; }
    public void setStatusNovo(String statusNovo) { this.statusNovo = statusNovo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
}

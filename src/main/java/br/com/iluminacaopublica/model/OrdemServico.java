package br.com.iluminacaopublica.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tb_ordem_servico", indexes = {
        @Index(name = "idx_os_status", columnList = "status"),
        @Index(name = "idx_os_prioridade", columnList = "prioridade")
})
public class OrdemServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String matriculaGestor;

    @Column(nullable = false, length = 100)
    private String equipeResponsavel;

    @Column(nullable = false, length = 20)
    private String prioridade = "MEDIA";

    @Column(nullable = false)
    private LocalDate prazoExecucao;

    @Column(nullable = false, length = 30)
    private String status = "ABERTA";

    @Column(nullable = false)
    private LocalDateTime dataAbertura = LocalDateTime.now();

    @Column
    private LocalDateTime dataFechamento;

    @Column(length = 500)
    private String observacoes;

    @Column(length = 500)
    private String motivoCancelamento;

    @OneToMany(mappedBy = "ordemServico")
    private List<Relato> relatos = new ArrayList<>();

    public OrdemServico() {}

    @PrePersist
    public void prePersist() {
        if (dataAbertura == null) {
            dataAbertura = LocalDateTime.now();
        }
        if (status == null || status.isBlank()) {
            status = "ABERTA";
        }
        if (prioridade == null || prioridade.isBlank()) {
            prioridade = "MEDIA";
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMatriculaGestor() { return matriculaGestor; }
    public void setMatriculaGestor(String matriculaGestor) { this.matriculaGestor = matriculaGestor; }

    public String getEquipeResponsavel() { return equipeResponsavel; }
    public void setEquipeResponsavel(String equipeResponsavel) { this.equipeResponsavel = equipeResponsavel; }

    public String getPrioridade() { return prioridade; }
    public void setPrioridade(String prioridade) { this.prioridade = prioridade; }

    public LocalDate getPrazoExecucao() { return prazoExecucao; }
    public void setPrazoExecucao(LocalDate prazoExecucao) { this.prazoExecucao = prazoExecucao; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getDataAbertura() { return dataAbertura; }
    public void setDataAbertura(LocalDateTime dataAbertura) { this.dataAbertura = dataAbertura; }

    public LocalDateTime getDataFechamento() { return dataFechamento; }
    public void setDataFechamento(LocalDateTime dataFechamento) { this.dataFechamento = dataFechamento; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }

    public String getMotivoCancelamento() { return motivoCancelamento; }
    public void setMotivoCancelamento(String motivoCancelamento) { this.motivoCancelamento = motivoCancelamento; }

    public List<Relato> getRelatos() { return relatos; }
    public void setRelatos(List<Relato> relatos) { this.relatos = relatos; }
}

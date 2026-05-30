package br.com.iluminacaopublica.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tb_relato", indexes = {
        @Index(name = "idx_relato_status", columnList = "status"),
        @Index(name = "idx_relato_bairro", columnList = "bairro"),
        @Index(name = "idx_relato_data", columnList = "data_registro")
})
public class Relato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 8)
    private String cep;

    @Column(nullable = false, length = 150)
    private String rua;

    @Column(nullable = false, length = 100)
    private String bairro;

    @Column(length = 300)
    private String pontoReferencia;

    @Column(nullable = false, length = 40)
    private String tipoProblema;

    @Column(nullable = false, length = 500)
    private String descricao;

    @Column(nullable = false, length = 25)
    private String status = "PENDENTE";

    @Column(nullable = false)
    private LocalDateTime dataRegistro = LocalDateTime.now();

    @Column(nullable = false, length = 50)
    private String latitude;

    @Column(nullable = false, length = 50)
    private String longitude;

    @Column(nullable = false, length = 255)
    private String nomeFoto;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cidadao_id", nullable = false)
    private Cidadao cidadao;

    @ManyToOne
    @JoinColumn(name = "ordem_servico_id")
    private OrdemServico ordemServico;

    @Column(length = 500)
    private String motivoFechamento;

    public Relato() {}

    @PrePersist
    public void prePersist() {
        if (status == null || status.isBlank()) {
            status = "PENDENTE";
        }
        if (dataRegistro == null) {
            dataRegistro = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCep() { return cep; }
    public void setCep(String cep) { this.cep = cep; }

    public String getRua() { return rua; }
    public void setRua(String rua) { this.rua = rua; }

    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }

    public String getPontoReferencia() { return pontoReferencia; }
    public void setPontoReferencia(String pontoReferencia) { this.pontoReferencia = pontoReferencia; }

    public String getTipoProblema() { return tipoProblema; }
    public void setTipoProblema(String tipoProblema) { this.tipoProblema = tipoProblema; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getDataRegistro() { return dataRegistro; }
    public void setDataRegistro(LocalDateTime dataRegistro) { this.dataRegistro = dataRegistro; }

    public String getLatitude() { return latitude; }
    public void setLatitude(String latitude) { this.latitude = latitude; }

    public String getLongitude() { return longitude; }
    public void setLongitude(String longitude) { this.longitude = longitude; }

    public String getNomeFoto() { return nomeFoto; }
    public void setNomeFoto(String nomeFoto) { this.nomeFoto = nomeFoto; }

    public Cidadao getCidadao() { return cidadao; }
    public void setCidadao(Cidadao cidadao) { this.cidadao = cidadao; }

    public OrdemServico getOrdemServico() { return ordemServico; }
    public void setOrdemServico(OrdemServico ordemServico) { this.ordemServico = ordemServico; }

    public String getMotivoFechamento() { return motivoFechamento; }
    public void setMotivoFechamento(String motivoFechamento) { this.motivoFechamento = motivoFechamento; }
}

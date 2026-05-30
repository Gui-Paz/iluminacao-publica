package br.com.iluminacaopublica.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "tb_administrador")
public class Administrador extends Usuario {

    @Column(nullable = false, unique = true, length = 50)
    private String matricula;

    @Column(length = 40)
    private String nivelAcesso = "ADMINISTRADOR_GERAL";

    @Column(length = 80)
    private String regional = "GERAL";

    public Administrador() {}

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public String getNivelAcesso() { return nivelAcesso; }
    public void setNivelAcesso(String nivelAcesso) { this.nivelAcesso = nivelAcesso; }

    public String getRegional() { return regional; }
    public void setRegional(String regional) { this.regional = regional; }
}

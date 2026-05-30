package br.com.iluminacaopublica.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "tb_cidadao")
public class Cidadao extends Usuario {

    public Cidadao() {}
}

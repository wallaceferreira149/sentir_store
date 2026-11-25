package dev.arcanus.api_store.fabricante.entity;

import dev.arcanus.api_store.comum.BaseEntity;
import dev.arcanus.api_store.loja.entity.Loja;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "fabricante")
public class Fabricante extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loja_id", nullable = false)
    private Loja loja;

    @Column(nullable = false, length = 160)
    private String nome;

    @Column(length = 160)
    private String contato;

    @Column(name = "minimo_padrao", nullable = false)
    private int minimoPadrao = 12;

    public Loja getLoja() {
        return loja;
    }

    public void setLoja(Loja loja) {
        this.loja = loja;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getContato() {
        return contato;
    }

    public void setContato(String contato) {
        this.contato = contato;
    }

    public int getMinimoPadrao() {
        return minimoPadrao;
    }

    public void setMinimoPadrao(int minimoPadrao) {
        this.minimoPadrao = minimoPadrao;
    }
}

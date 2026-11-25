package dev.arcanus.api_store.cliente.entity;

import dev.arcanus.api_store.comum.BaseEntity;
import dev.arcanus.api_store.loja.entity.Loja;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "cliente")
public class Cliente extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loja_id", nullable = false)
    private Loja loja;

    @Column(nullable = false, length = 160)
    private String nome;

    @Column(nullable = false, length = 20)
    private String telefone;

    @Column(name = "codigo_acesso_hash", nullable = false, length = 255)
    private String codigoAcessoHash;

    @Column(name = "consentimento_em", nullable = false)
    private Instant consentimentoEm;

    @Column(name = "consentimento_texto", nullable = false, length = 500)
    private String consentimentoTexto;

    @Column(nullable = false)
    private boolean ativo = true;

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

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getCodigoAcessoHash() {
        return codigoAcessoHash;
    }

    public void setCodigoAcessoHash(String codigoAcessoHash) {
        this.codigoAcessoHash = codigoAcessoHash;
    }

    public Instant getConsentimentoEm() {
        return consentimentoEm;
    }

    public void setConsentimentoEm(Instant consentimentoEm) {
        this.consentimentoEm = consentimentoEm;
    }

    public String getConsentimentoTexto() {
        return consentimentoTexto;
    }

    public void setConsentimentoTexto(String consentimentoTexto) {
        this.consentimentoTexto = consentimentoTexto;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}

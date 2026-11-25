package dev.arcanus.api_store.catalogo.entity;

import dev.arcanus.api_store.comum.BaseEntity;
import dev.arcanus.api_store.fabricante.entity.Fabricante;
import dev.arcanus.api_store.loja.entity.Loja;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "catalogo")
public class Catalogo extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loja_id", nullable = false)
    private Loja loja;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fabricante_id", nullable = false)
    private Fabricante fabricante;

    @Column(nullable = false, length = 160)
    private String nome;

    @Column(name = "validade_inicio", nullable = false)
    private LocalDate validadeInicio;

    @Column(name = "validade_fim", nullable = false)
    private LocalDate validadeFim;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal comissao;

    @Column(name = "minimo_pecas", nullable = false)
    private int minimoPecas = 12;

    @Column(name = "prazo_confirmacao_horas", nullable = false)
    private int prazoConfirmacaoHoras = 48;

    @Column(name = "prazo_estoque_horas", nullable = false)
    private int prazoEstoqueHoras = 48;

    @Column(name = "prazo_pagamento_horas", nullable = false)
    private int prazoPagamentoHoras = 48;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CatalogoStatus status = CatalogoStatus.RASCUNHO;

    public Loja getLoja() {
        return loja;
    }

    public void setLoja(Loja loja) {
        this.loja = loja;
    }

    public Fabricante getFabricante() {
        return fabricante;
    }

    public void setFabricante(Fabricante fabricante) {
        this.fabricante = fabricante;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public LocalDate getValidadeInicio() {
        return validadeInicio;
    }

    public void setValidadeInicio(LocalDate validadeInicio) {
        this.validadeInicio = validadeInicio;
    }

    public LocalDate getValidadeFim() {
        return validadeFim;
    }

    public void setValidadeFim(LocalDate validadeFim) {
        this.validadeFim = validadeFim;
    }

    public BigDecimal getComissao() {
        return comissao;
    }

    public void setComissao(BigDecimal comissao) {
        this.comissao = comissao;
    }

    public int getMinimoPecas() {
        return minimoPecas;
    }

    public void setMinimoPecas(int minimoPecas) {
        this.minimoPecas = minimoPecas;
    }

    public int getPrazoConfirmacaoHoras() {
        return prazoConfirmacaoHoras;
    }

    public void setPrazoConfirmacaoHoras(int prazoConfirmacaoHoras) {
        this.prazoConfirmacaoHoras = prazoConfirmacaoHoras;
    }

    public int getPrazoEstoqueHoras() {
        return prazoEstoqueHoras;
    }

    public void setPrazoEstoqueHoras(int prazoEstoqueHoras) {
        this.prazoEstoqueHoras = prazoEstoqueHoras;
    }

    public int getPrazoPagamentoHoras() {
        return prazoPagamentoHoras;
    }

    public void setPrazoPagamentoHoras(int prazoPagamentoHoras) {
        this.prazoPagamentoHoras = prazoPagamentoHoras;
    }

    public CatalogoStatus getStatus() {
        return status;
    }

    public void setStatus(CatalogoStatus status) {
        this.status = status;
    }
}

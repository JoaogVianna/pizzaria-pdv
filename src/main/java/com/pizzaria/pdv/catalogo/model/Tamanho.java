package com.pizzaria.pdv.catalogo.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// @Entity diz ao JPA: "esta classe representa uma tabela"
// @Table liga a classe à tabela "tamanho" criada na V1
@Entity
@Table(name = "tamanho")
public class Tamanho {

    // @Id marca a chave primária.
    // IDENTITY: quem gera o id é o banco (o BIGSERIAL da migration)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    private int fatias;

    // O nome Java é camelCase, o da coluna é snake_case, por isso o @Column
    @Column(name = "max_sabores")
    private int maxSabores;

    // Dinheiro sempre em BigDecimal, nunca double
    @Column(name = "preco_base_montagem")
    private BigDecimal precoBaseMontagem;

    // O JPA exige um construtor vazio para criar objetos a partir do banco.
    // "protected" impede o resto do código de usar um Tamanho sem dados.
    protected Tamanho() {
    }

    public Tamanho(String nome, int fatias, int maxSabores, BigDecimal precoBaseMontagem) {
        this.nome = nome;
        this.fatias = fatias;
        this.maxSabores = maxSabores;
        this.precoBaseMontagem = precoBaseMontagem;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public int getFatias() {
        return fatias;
    }

    public int getMaxSabores() {
        return maxSabores;
    }

    public BigDecimal getPrecoBaseMontagem() {
        return precoBaseMontagem;
    }

    // Único jeito de mudar um tamanho existente
    public void atualizar(String nome, int fatias, int maxSabores, BigDecimal precoBaseMontagem) {
        this.nome = nome;
        this.fatias = fatias;
        this.maxSabores = maxSabores;
        this.precoBaseMontagem = precoBaseMontagem;
    }
}

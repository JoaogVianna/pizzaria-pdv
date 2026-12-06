package com.pizzaria.pdv.catalogo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "ingrediente")
public class Ingrediente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    @Column(name = "preco_extra")
    private BigDecimal precoExtra;

    protected Ingrediente() {
    }

    public Ingrediente(String nome, BigDecimal precoExtra) {
        this.nome = nome;
        this.precoExtra = precoExtra;
    }

    public void atualizar(String nome, BigDecimal precoExtra) {
        this.nome = nome;
        this.precoExtra = precoExtra;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPrecoExtra() {
        return precoExtra;
    }
}

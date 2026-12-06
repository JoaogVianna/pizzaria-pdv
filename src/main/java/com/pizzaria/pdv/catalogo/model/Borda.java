package com.pizzaria.pdv.catalogo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "borda")
public class Borda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    @Column(name = "preco_adicional")
    private BigDecimal precoAdicional;

    protected Borda() {
    }

    public Borda(String nome, BigDecimal precoAdicional) {
        this.nome = nome;
        this.precoAdicional = precoAdicional;
    }

    // Único jeito de mudar uma borda existente (a entidade não tem setters)
    public void atualizar(String nome, BigDecimal precoAdicional) {
        this.nome = nome;
        this.precoAdicional = precoAdicional;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPrecoAdicional() {
        return precoAdicional;
    }
}

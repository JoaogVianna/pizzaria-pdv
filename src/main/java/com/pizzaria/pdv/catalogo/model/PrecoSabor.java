package com.pizzaria.pdv.catalogo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "preco_sabor")
public class PrecoSabor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Muitos preços apontam para UM tamanho. A coluna tamanho_id guarda a chave.
    // LAZY: só busca o Tamanho quando alguém pedir (evita consultas à toa).
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tamanho_id")
    private Tamanho tamanho;

    @Enumerated(EnumType.STRING)
    private CategoriaSabor categoria;

    private BigDecimal preco;

    protected PrecoSabor() {
    }

    public Long getId() {
        return id;
    }

    public Tamanho getTamanho() {
        return tamanho;
    }

    public CategoriaSabor getCategoria() {
        return categoria;
    }

    public BigDecimal getPreco() {
        return preco;
    }
}

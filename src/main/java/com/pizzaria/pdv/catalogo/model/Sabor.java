package com.pizzaria.pdv.catalogo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "sabor")
public class Sabor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    // STRING grava o NOME do enum ('DOCE'). O padrão (ORDINAL) gravaria 0, 1, 2:
    // se alguém trocasse a ordem do enum, os dados do banco ficariam errados.
    @Enumerated(EnumType.STRING)
    private CategoriaSabor categoria;

    // Relação N:N pela tabela de ligação sabor_ingrediente.
    // joinColumns = coluna que aponta para ESTA entidade (sabor_id)
    // inverseJoinColumns = coluna que aponta para a OUTRA (ingrediente_id)
    // Por padrão é LAZY: os ingredientes só são buscados quando alguém os usa.
    @ManyToMany
    @JoinTable(
            name = "sabor_ingrediente",
            joinColumns = @JoinColumn(name = "sabor_id"),
            inverseJoinColumns = @JoinColumn(name = "ingrediente_id"))
    private Set<Ingrediente> ingredientes = new LinkedHashSet<>();

    protected Sabor() {
    }

    public Sabor(String nome, CategoriaSabor categoria) {
        this.nome = nome;
        this.categoria = categoria;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public CategoriaSabor getCategoria() {
        return categoria;
    }

    public Set<Ingrediente> getIngredientes() {
        return ingredientes;
    }

    // Troca nome, categoria e a lista inteira de ingredientes
    public void atualizar(String nome, CategoriaSabor categoria, Set<Ingrediente> novosIngredientes) {
        this.nome = nome;
        this.categoria = categoria;
        this.ingredientes.clear();
        this.ingredientes.addAll(novosIngredientes);
    }
}

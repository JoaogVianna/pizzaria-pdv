package com.pizzaria.pdv.pedido;

import com.pizzaria.pdv.catalogo.model.Borda;
import com.pizzaria.pdv.catalogo.model.Ingrediente;
import com.pizzaria.pdv.catalogo.model.Sabor;
import com.pizzaria.pdv.catalogo.model.Tamanho;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "item_pedido")
public class ItemPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id")
    private Pedido pedido;

    @Enumerated(EnumType.STRING)
    private ModoPizza modo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tamanho_id")
    private Tamanho tamanho;

    // sem optional = false: borda é opcional (a coluna aceita NULL)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borda_id")
    private Borda borda;

    private int quantidade;

    // Preço CONGELADO no momento do pedido: se o catálogo mudar depois,
    // o pedido antigo continua com o valor que o cliente pagou.
    @Column(name = "preco_unitario")
    private BigDecimal precoUnitario;

    private String observacao;

    @ManyToMany
    @JoinTable(
            name = "item_pedido_sabor",
            joinColumns = @JoinColumn(name = "item_pedido_id"),
            inverseJoinColumns = @JoinColumn(name = "sabor_id"))
    private Set<Sabor> sabores = new LinkedHashSet<>();

    @ManyToMany
    @JoinTable(
            name = "item_pedido_ingrediente",
            joinColumns = @JoinColumn(name = "item_pedido_id"),
            inverseJoinColumns = @JoinColumn(name = "ingrediente_id"))
    private Set<Ingrediente> ingredientes = new LinkedHashSet<>();

    protected ItemPedido() {
    }

    public ItemPedido(ModoPizza modo, Tamanho tamanho, Borda borda,
                      int quantidade, BigDecimal precoUnitario, String observacao) {
        this.modo = modo;
        this.tamanho = tamanho;
        this.borda = borda;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.observacao = observacao;
    }

    // Sem "public": só o Pedido (mesmo pacote) chama isto, via adicionarItem
    void vincularA(Pedido pedido) {
        this.pedido = pedido;
    }

    public BigDecimal getSubtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

    public Long getId() {
        return id;
    }

    public ModoPizza getModo() {
        return modo;
    }

    public Tamanho getTamanho() {
        return tamanho;
    }

    public Borda getBorda() {
        return borda;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public String getObservacao() {
        return observacao;
    }

    public Set<Sabor> getSabores() {
        return sabores;
    }

    public Set<Ingrediente> getIngredientes() {
        return ingredientes;
    }
}

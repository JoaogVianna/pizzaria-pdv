package com.pizzaria.pdv.pedido;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TipoPedido tipo;

    @Enumerated(EnumType.STRING)
    private StatusPedido status = StatusPedido.ABERTO;

    private String observacao;

    private BigDecimal total = BigDecimal.ZERO;

    @Column(name = "criado_em")
    private LocalDateTime criadoEm = LocalDateTime.now();

    // mappedBy = "pedido": quem guarda a chave (pedido_id) é o ItemPedido.
    // cascade ALL: salvar o pedido salva os itens junto.
    // orphanRemoval: tirar um item da lista apaga ele do banco.
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPedido> itens = new ArrayList<>();

    protected Pedido() {
    }

    public Pedido(TipoPedido tipo, String observacao) {
        this.tipo = tipo;
        this.observacao = observacao;
    }

    // Único jeito de colocar item no pedido: mantém os dois lados da relação
    // e o total sempre coerentes.
    public void adicionarItem(ItemPedido item) {
        item.vincularA(this);
        itens.add(item);
        total = total.add(item.getSubtotal());
    }

    public Long getId() {
        return id;
    }

    public TipoPedido getTipo() {
        return tipo;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public String getObservacao() {
        return observacao;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }
}

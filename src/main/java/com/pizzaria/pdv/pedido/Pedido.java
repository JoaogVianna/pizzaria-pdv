package com.pizzaria.pdv.pedido;

import com.pizzaria.pdv.pizza.RegraDeNegocioException;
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

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPedido> itens = new ArrayList<>();

    protected Pedido() {
    }

    public Pedido(TipoPedido tipo, String observacao) {
        this.tipo = tipo;
        this.observacao = observacao;
    }

    public void adicionarItem(ItemPedido item) {
        item.vincularA(this);
        itens.add(item);
        total = total.add(item.getSubtotal());
    }

    // Único jeito de mudar o status: só aceita transições válidas.
    public void mudarStatus(StatusPedido novo) {
        if (!transicaoPermitida(novo)) {
            throw new RegraDeNegocioException(
                    "Transição inválida para pedido " + tipo + ": " + status + " -> " + novo);
        }
        this.status = novo;
    }

    private boolean transicaoPermitida(StatusPedido novo) {
        return switch (status) {
            case ABERTO -> novo == StatusPedido.EM_PREPARO || novo == StatusPedido.CANCELADO;
            case EM_PREPARO -> novo == StatusPedido.PRONTO || novo == StatusPedido.CANCELADO;
            case PRONTO -> tipo == TipoPedido.DELIVERY
                    ? novo == StatusPedido.SAIU_PARA_ENTREGA
                    : novo == StatusPedido.ENTREGUE;
            case SAIU_PARA_ENTREGA -> novo == StatusPedido.ENTREGUE;
            case ENTREGUE, CANCELADO -> false;
        };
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

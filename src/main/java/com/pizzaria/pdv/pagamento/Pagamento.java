package com.pizzaria.pdv.pagamento;

import com.pizzaria.pdv.caixa.Caixa;
import com.pizzaria.pdv.pedido.Pedido;
import jakarta.persistence.Column;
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
import java.time.LocalDateTime;

@Entity
@Table(name = "pagamento")
public class Pagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id")
    private Pedido pedido;

    // Em qual caixa o dinheiro entrou. Fica vazio nos pagamentos antigos (de teste).
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "caixa_id")
    private Caixa caixa;

    @Enumerated(EnumType.STRING)
    private FormaPagamento forma;

    // quanto ABATEU da conta
    private BigDecimal valor;

    // quanto o cliente entregou (só faz sentido em dinheiro)
    @Column(name = "valor_recebido")
    private BigDecimal valorRecebido;

    private BigDecimal troco;

    @Column(name = "pago_em")
    private LocalDateTime pagoEm = LocalDateTime.now();

    protected Pagamento() {
    }

    public Pagamento(Pedido pedido, FormaPagamento forma, BigDecimal valor,
                     BigDecimal valorRecebido, BigDecimal troco) {
        this.pedido = pedido;
        this.forma = forma;
        this.valor = valor;
        this.valorRecebido = valorRecebido;
        this.troco = troco;
    }

    public void vincularAoCaixa(Caixa caixa) {
        this.caixa = caixa;
    }

    public Long getId() {
        return id;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public Caixa getCaixa() {
        return caixa;
    }

    public FormaPagamento getForma() {
        return forma;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public BigDecimal getValorRecebido() {
        return valorRecebido;
    }

    public BigDecimal getTroco() {
        return troco;
    }

    public LocalDateTime getPagoEm() {
        return pagoEm;
    }
}

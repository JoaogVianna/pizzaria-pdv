package com.pizzaria.pdv.pedido;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.pizzaria.pdv.pizza.RegraDeNegocioException;
import org.junit.jupiter.api.Test;

class PedidoStatusTest {

    @Test
    void fluxoDeBalcaoVaiDoPreparoDireitoParaEntregue() {
        Pedido p = new Pedido(TipoPedido.BALCAO, null);

        p.mudarStatus(StatusPedido.EM_PREPARO);
        p.mudarStatus(StatusPedido.PRONTO);
        p.mudarStatus(StatusPedido.ENTREGUE);

        assertThat(p.getStatus()).isEqualTo(StatusPedido.ENTREGUE);
    }

    @Test
    void deliveryPassaPorSaiuParaEntrega() {
        Pedido p = new Pedido(TipoPedido.DELIVERY, null);

        p.mudarStatus(StatusPedido.EM_PREPARO);
        p.mudarStatus(StatusPedido.PRONTO);
        p.mudarStatus(StatusPedido.SAIU_PARA_ENTREGA);
        p.mudarStatus(StatusPedido.ENTREGUE);

        assertThat(p.getStatus()).isEqualTo(StatusPedido.ENTREGUE);
    }

    @Test
    void deliveryNaoPulaDoProntoParaEntregue() {
        Pedido p = new Pedido(TipoPedido.DELIVERY, null);
        p.mudarStatus(StatusPedido.EM_PREPARO);
        p.mudarStatus(StatusPedido.PRONTO);

        assertThatThrownBy(() -> p.mudarStatus(StatusPedido.ENTREGUE))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void balcaoNaoUsaSaiuParaEntrega() {
        Pedido p = new Pedido(TipoPedido.BALCAO, null);
        p.mudarStatus(StatusPedido.EM_PREPARO);
        p.mudarStatus(StatusPedido.PRONTO);

        assertThatThrownBy(() -> p.mudarStatus(StatusPedido.SAIU_PARA_ENTREGA))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void naoPulaEtapas() {
        Pedido p = new Pedido(TipoPedido.MESA, null);

        assertThatThrownBy(() -> p.mudarStatus(StatusPedido.PRONTO))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("ABERTO -> PRONTO");
    }

    @Test
    void cancelaApenasAteEmPreparo() {
        Pedido aberto = new Pedido(TipoPedido.MESA, null);
        aberto.mudarStatus(StatusPedido.CANCELADO);
        assertThat(aberto.getStatus()).isEqualTo(StatusPedido.CANCELADO);

        Pedido pronto = new Pedido(TipoPedido.MESA, null);
        pronto.mudarStatus(StatusPedido.EM_PREPARO);
        pronto.mudarStatus(StatusPedido.PRONTO);
        assertThatThrownBy(() -> pronto.mudarStatus(StatusPedido.CANCELADO))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void estadosFinaisNaoMudam() {
        Pedido p = new Pedido(TipoPedido.BALCAO, null);
        p.mudarStatus(StatusPedido.CANCELADO);

        assertThatThrownBy(() -> p.mudarStatus(StatusPedido.EM_PREPARO))
                .isInstanceOf(RegraDeNegocioException.class);
    }
}

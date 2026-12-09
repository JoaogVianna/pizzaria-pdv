package com.pizzaria.pdv.pedido;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.pizzaria.pdv.pizza.RegraDeNegocioException;
import org.junit.jupiter.api.Test;

class PedidoEntregaTest {

    private Endereco enderecoCompleto() {
        return new Endereco("01310-100", "Av. Paulista", "1000", null, "Bela Vista", "São Paulo", "sp");
    }

    @Test
    void deliveryCompletoNormalizaTelefoneECep() {
        Pedido p = new Pedido(TipoPedido.DELIVERY, null);
        p.definirCliente("Maria", "+55 (11) 91234-5678", enderecoCompleto());

        assertThat(p.getClienteTelefone()).isEqualTo("11912345678");
        assertThat(p.getEndereco().cep()).isEqualTo("01310100");
        assertThat(p.getEndereco().uf()).isEqualTo("SP");
    }

    @Test
    void deliverySemEnderecoEhRejeitado() {
        Pedido p = new Pedido(TipoPedido.DELIVERY, null);
        assertThatThrownBy(() -> p.definirCliente("Maria", "11912345678", null))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("endereço");
    }

    @Test
    void deliverySemTelefoneValidoEhRejeitado() {
        Pedido p = new Pedido(TipoPedido.DELIVERY, null);
        assertThatThrownBy(() -> p.definirCliente("Maria", "123", enderecoCompleto()))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("telefone");
    }

    @Test
    void deliverySemNomeEhRejeitado() {
        Pedido p = new Pedido(TipoPedido.DELIVERY, null);
        assertThatThrownBy(() -> p.definirCliente("  ", "11912345678", enderecoCompleto()))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("nome");
    }

    @Test
    void balcaoIgnoraEnderecoEAceitaClienteOpcional() {
        Pedido p = new Pedido(TipoPedido.BALCAO, null);
        p.definirCliente(null, null, enderecoCompleto());

        assertThat(p.getEndereco()).isNull();
        assertThat(p.getClienteTelefone()).isNull();
    }
}

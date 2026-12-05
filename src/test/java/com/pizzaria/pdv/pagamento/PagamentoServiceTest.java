package com.pizzaria.pdv.pagamento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.pizzaria.pdv.caixa.Caixa;
import com.pizzaria.pdv.caixa.CaixaRepository;
import com.pizzaria.pdv.caixa.StatusCaixa;
import com.pizzaria.pdv.pedido.Pedido;
import com.pizzaria.pdv.pedido.PedidoRepository;
import com.pizzaria.pdv.pedido.StatusPedido;
import com.pizzaria.pdv.pedido.TipoPedido;
import com.pizzaria.pdv.pizza.RegraDeNegocioException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PagamentoServiceTest {

    @Mock PedidoRepository pedidos;
    @Mock PagamentoRepository pagamentos;
    @Mock CaixaRepository caixas;

    PagamentoService service;
    Pedido pedido;
    // "banco" em memória: o save adiciona, a consulta lê daqui
    List<Pagamento> salvos = new ArrayList<>();

    @BeforeEach
    void preparar() {
        service = new PagamentoService(pedidos, pagamentos, caixas);

        pedido = new Pedido(TipoPedido.BALCAO, null);
        ReflectionTestUtils.setField(pedido, "id", 1L);
        ReflectionTestUtils.setField(pedido, "total", new BigDecimal("200.00"));

        when(pedidos.findById(1L)).thenReturn(Optional.of(pedido));
        when(caixas.findByStatus(StatusCaixa.ABERTO))
                .thenReturn(Optional.of(new Caixa("Teste", BigDecimal.ZERO)));
        when(pagamentos.findByPedidoIdOrderByPagoEmAsc(1L)).thenAnswer(i -> List.copyOf(salvos));
        when(pagamentos.save(any(Pagamento.class))).thenAnswer(i -> {
            Pagamento p = i.getArgument(0);
            salvos.add(p);
            return p;
        });
    }

    @Test
    void dinheiroCalculaOTroco() {
        ResumoPagamentoResponse r = service.pagar(1L, new PagarRequest(
                FormaPagamento.DINHEIRO, new BigDecimal("68.00"), new BigDecimal("100.00")));

        assertThat(r.pagamentos().get(0).troco()).isEqualByComparingTo("32.00");
        assertThat(r.pago()).isEqualByComparingTo("68.00");
        assertThat(r.saldo()).isEqualByComparingTo("132.00");
        assertThat(r.quitado()).isFalse();
    }

    @Test
    void dinheiroSemValorRecebidoNaoTemTroco() {
        ResumoPagamentoResponse r = service.pagar(1L, new PagarRequest(
                FormaPagamento.DINHEIRO, new BigDecimal("50.00"), null));

        assertThat(r.pagamentos().get(0).troco()).isEqualByComparingTo("0.00");
    }

    @Test
    void pagamentosParciaisQuitamOPedido() {
        service.pagar(1L, new PagarRequest(FormaPagamento.PIX, new BigDecimal("120.00"), null));
        ResumoPagamentoResponse r = service.pagar(1L, new PagarRequest(
                FormaPagamento.CARTAO_CREDITO, new BigDecimal("80.00"), null));

        assertThat(r.pago()).isEqualByComparingTo("200.00");
        assertThat(r.saldo()).isEqualByComparingTo("0.00");
        assertThat(r.quitado()).isTrue();
        assertThat(r.pagamentos()).hasSize(2);
    }

    @Test
    void pagamentoFicaVinculadoAoCaixaAberto() {
        service.pagar(1L, new PagarRequest(FormaPagamento.PIX, new BigDecimal("10.00"), null));

        assertThat(salvos.get(0).getCaixa()).isNotNull();
        assertThat(salvos.get(0).getCaixa().getOperador()).isEqualTo("Teste");
    }

    @Test
    void rejeitaPagamentoSemCaixaAberto() {
        when(caixas.findByStatus(StatusCaixa.ABERTO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.pagar(1L, new PagarRequest(
                FormaPagamento.PIX, new BigDecimal("10.00"), null)))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("caixa aberto");
    }

    @Test
    void rejeitaValorMaiorQueOSaldo() {
        assertThatThrownBy(() -> service.pagar(1L, new PagarRequest(
                FormaPagamento.PIX, new BigDecimal("250.00"), null)))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("maior que o saldo");
    }

    @Test
    void rejeitaPagamentoDePedidoQuitado() {
        service.pagar(1L, new PagarRequest(FormaPagamento.PIX, new BigDecimal("200.00"), null));

        assertThatThrownBy(() -> service.pagar(1L, new PagarRequest(
                FormaPagamento.PIX, new BigDecimal("1.00"), null)))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("quitado");
    }

    @Test
    void rejeitaPagamentoDePedidoCancelado() {
        pedido.mudarStatus(StatusPedido.CANCELADO);

        assertThatThrownBy(() -> service.pagar(1L, new PagarRequest(
                FormaPagamento.PIX, new BigDecimal("10.00"), null)))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("cancelado");
    }

    @Test
    void rejeitaValorRecebidoMenorQueOValor() {
        assertThatThrownBy(() -> service.pagar(1L, new PagarRequest(
                FormaPagamento.DINHEIRO, new BigDecimal("50.00"), new BigDecimal("30.00"))))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("menor");
    }

    @Test
    void valorRecebidoSoVaiParaDinheiro() {
        assertThatThrownBy(() -> service.pagar(1L, new PagarRequest(
                FormaPagamento.PIX, new BigDecimal("50.00"), new BigDecimal("60.00"))))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("dinheiro");
    }
}

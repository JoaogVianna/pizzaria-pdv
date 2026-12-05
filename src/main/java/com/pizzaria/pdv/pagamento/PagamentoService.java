package com.pizzaria.pdv.pagamento;

import com.pizzaria.pdv.caixa.Caixa;
import com.pizzaria.pdv.caixa.CaixaRepository;
import com.pizzaria.pdv.caixa.StatusCaixa;
import com.pizzaria.pdv.pedido.Pedido;
import com.pizzaria.pdv.pedido.PedidoRepository;
import com.pizzaria.pdv.pedido.StatusPedido;
import com.pizzaria.pdv.pizza.RegraDeNegocioException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PagamentoService {

    private final PedidoRepository pedidos;
    private final PagamentoRepository pagamentos;
    private final CaixaRepository caixas;

    public PagamentoService(PedidoRepository pedidos, PagamentoRepository pagamentos,
                            CaixaRepository caixas) {
        this.pedidos = pedidos;
        this.pagamentos = pagamentos;
        this.caixas = caixas;
    }

    @Transactional
    public ResumoPagamentoResponse pagar(Long pedidoId, PagarRequest req) {
        Pedido pedido = buscarPedido(pedidoId);

        if (pedido.getStatus() == StatusPedido.CANCELADO) {
            throw new RegraDeNegocioException("Pedido cancelado não aceita pagamento");
        }

        Caixa caixa = caixas.findByStatus(StatusCaixa.ABERTO)
                .orElseThrow(() -> new RegraDeNegocioException(
                        "Não há caixa aberto: abra o caixa antes de receber pagamentos"));

        BigDecimal saldo = pedido.getTotal().subtract(totalPago(pedidoId));
        if (saldo.signum() <= 0) {
            throw new RegraDeNegocioException("Pedido já está quitado");
        }
        if (req.valor().compareTo(saldo) > 0) {
            throw new RegraDeNegocioException(
                    "Valor " + req.valor() + " é maior que o saldo do pedido (" + saldo + ")");
        }

        BigDecimal recebido = req.valorRecebido();
        BigDecimal troco = BigDecimal.ZERO;
        if (req.forma() == FormaPagamento.DINHEIRO) {
            if (recebido == null) {
                recebido = req.valor();
            }
            if (recebido.compareTo(req.valor()) < 0) {
                throw new RegraDeNegocioException(
                        "Valor recebido é menor que o valor a pagar");
            }
            troco = recebido.subtract(req.valor());
        } else if (recebido != null) {
            throw new RegraDeNegocioException("valorRecebido só vale para pagamento em dinheiro");
        }

        Pagamento pagamento = new Pagamento(pedido, req.forma(), req.valor(), recebido, troco);
        pagamento.vincularAoCaixa(caixa);
        pagamentos.save(pagamento);
        return resumo(pedido);
    }

    @Transactional(readOnly = true)
    public ResumoPagamentoResponse resumo(Long pedidoId) {
        return resumo(buscarPedido(pedidoId));
    }

    private ResumoPagamentoResponse resumo(Pedido pedido) {
        List<Pagamento> lista = pagamentos.findByPedidoIdOrderByPagoEmAsc(pedido.getId());
        BigDecimal pago = soma(lista);
        BigDecimal saldo = pedido.getTotal().subtract(pago);
        return new ResumoPagamentoResponse(
                pedido.getId(), pedido.getTotal(), pago, saldo, saldo.signum() <= 0,
                lista.stream().map(PagamentoResponse::de).toList());
    }

    private BigDecimal totalPago(Long pedidoId) {
        return soma(pagamentos.findByPedidoIdOrderByPagoEmAsc(pedidoId));
    }

    private static BigDecimal soma(List<Pagamento> lista) {
        return lista.stream().map(Pagamento::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Pedido buscarPedido(Long id) {
        return pedidos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pedido não encontrado: " + id));
    }
}

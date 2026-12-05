package com.pizzaria.pdv.pagamento;

import java.math.BigDecimal;
import java.util.List;

public record ResumoPagamentoResponse(
        Long pedidoId,
        BigDecimal total,
        BigDecimal pago,
        BigDecimal saldo,
        boolean quitado,
        List<PagamentoResponse> pagamentos) {
}

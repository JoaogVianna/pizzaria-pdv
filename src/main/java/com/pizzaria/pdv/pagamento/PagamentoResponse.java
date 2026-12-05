package com.pizzaria.pdv.pagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResponse(
        Long id,
        FormaPagamento forma,
        BigDecimal valor,
        BigDecimal valorRecebido,
        BigDecimal troco,
        LocalDateTime pagoEm) {

    public static PagamentoResponse de(Pagamento p) {
        return new PagamentoResponse(
                p.getId(), p.getForma(), p.getValor(),
                p.getValorRecebido(), p.getTroco(), p.getPagoEm());
    }
}

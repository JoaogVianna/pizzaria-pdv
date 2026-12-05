package com.pizzaria.pdv.caixa;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovimentacaoResponse(
        Long id, TipoMovimentacao tipo, BigDecimal valor, String motivo, LocalDateTime criadoEm) {

    public static MovimentacaoResponse de(MovimentacaoCaixa m) {
        return new MovimentacaoResponse(
                m.getId(), m.getTipo(), m.getValor(), m.getMotivo(), m.getCriadoEm());
    }
}

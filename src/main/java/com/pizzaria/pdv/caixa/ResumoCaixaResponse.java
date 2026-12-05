package com.pizzaria.pdv.caixa;

import com.pizzaria.pdv.pagamento.FormaPagamento;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record ResumoCaixaResponse(
        Long id,
        String operador,
        StatusCaixa status,
        LocalDateTime abertoEm,
        LocalDateTime fechadoEm,
        BigDecimal valorInicial,
        Map<FormaPagamento, BigDecimal> totalPorForma,
        BigDecimal totalRecebido,
        BigDecimal suprimentos,
        BigDecimal sangrias,
        BigDecimal valorEsperadoEmDinheiro,
        BigDecimal valorContado,
        BigDecimal diferenca,
        List<MovimentacaoResponse> movimentacoes) {
}

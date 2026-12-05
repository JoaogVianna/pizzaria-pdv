package com.pizzaria.pdv.pagamento;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record PagarRequest(
        @NotNull FormaPagamento forma,
        @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal valor,
        @Digits(integer = 8, fraction = 2) BigDecimal valorRecebido) {
}

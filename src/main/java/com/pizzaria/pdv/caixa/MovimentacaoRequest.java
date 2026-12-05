package com.pizzaria.pdv.caixa;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record MovimentacaoRequest(
        @NotNull TipoMovimentacao tipo,
        @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal valor,
        @NotBlank @Size(max = 120) String motivo) {
}

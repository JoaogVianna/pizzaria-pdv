package com.pizzaria.pdv.catalogo.controller;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record TamanhoRequest(
        @NotBlank @Size(max = 30) String nome,
        @NotNull @Min(1) Integer fatias,
        @NotNull @Min(1) Integer maxSabores,
        @NotNull @DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal precoBaseMontagem) {
}

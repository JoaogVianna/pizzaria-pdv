package com.pizzaria.pdv.pizza;

import java.math.BigDecimal;
import java.util.List;

public record CalculoPizzaResponse(
        String tamanho,
        List<String> sabores,
        String borda,
        BigDecimal precoSabores,
        BigDecimal precoBorda,
        BigDecimal total) {
}

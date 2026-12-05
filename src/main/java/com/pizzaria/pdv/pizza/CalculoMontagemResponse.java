package com.pizzaria.pdv.pizza;

import java.math.BigDecimal;
import java.util.List;

public record CalculoMontagemResponse(
        String tamanho,
        List<String> ingredientes,
        String borda,
        BigDecimal precoBase,
        BigDecimal precoIngredientes,
        BigDecimal precoBorda,
        BigDecimal total) {
}

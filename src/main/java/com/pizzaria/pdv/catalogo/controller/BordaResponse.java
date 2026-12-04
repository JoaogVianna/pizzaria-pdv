package com.pizzaria.pdv.catalogo.controller;

import com.pizzaria.pdv.catalogo.model.Borda;
import java.math.BigDecimal;

public record BordaResponse(Long id, String nome, BigDecimal precoAdicional) {

    public static BordaResponse de(Borda b) {
        return new BordaResponse(b.getId(), b.getNome(), b.getPrecoAdicional());
    }
}

package com.pizzaria.pdv.catalogo.controller;

import com.pizzaria.pdv.catalogo.model.Ingrediente;
import java.math.BigDecimal;

public record IngredienteResponse(Long id, String nome, BigDecimal precoExtra) {

    public static IngredienteResponse de(Ingrediente i) {
        return new IngredienteResponse(i.getId(), i.getNome(), i.getPrecoExtra());
    }
}

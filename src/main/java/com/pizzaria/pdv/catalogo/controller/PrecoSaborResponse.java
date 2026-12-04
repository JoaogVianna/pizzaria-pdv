package com.pizzaria.pdv.catalogo.controller;

import com.pizzaria.pdv.catalogo.model.CategoriaSabor;
import com.pizzaria.pdv.catalogo.model.PrecoSabor;
import java.math.BigDecimal;

public record PrecoSaborResponse(
        Long id,
        String tamanho,
        CategoriaSabor categoria,
        BigDecimal preco) {

    public static PrecoSaborResponse de(PrecoSabor p) {
        return new PrecoSaborResponse(
                p.getId(), p.getTamanho().getNome(), p.getCategoria(), p.getPreco());
    }
}

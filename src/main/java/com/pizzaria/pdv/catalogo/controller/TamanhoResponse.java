package com.pizzaria.pdv.catalogo.controller;

import com.pizzaria.pdv.catalogo.model.Tamanho;
import java.math.BigDecimal;

// record = classe de dados imutável, com getters e construtor automáticos
public record TamanhoResponse(
        Long id,
        String nome,
        int fatias,
        int maxSabores,
        BigDecimal precoBaseMontagem) {

    public static TamanhoResponse de(Tamanho t) {
        return new TamanhoResponse(
                t.getId(), t.getNome(), t.getFatias(),
                t.getMaxSabores(), t.getPrecoBaseMontagem());
    }
}

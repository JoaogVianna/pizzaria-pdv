package com.pizzaria.pdv.catalogo.controller;

import com.pizzaria.pdv.catalogo.model.CategoriaSabor;
import com.pizzaria.pdv.catalogo.model.Ingrediente;
import com.pizzaria.pdv.catalogo.model.Sabor;
import java.util.List;

public record SaborResponse(
        Long id,
        String nome,
        CategoriaSabor categoria,
        List<String> ingredientes) {

    public static SaborResponse de(Sabor s) {
        List<String> nomes = s.getIngredientes().stream()
                .map(Ingrediente::getNome)
                .sorted()
                .toList();
        return new SaborResponse(s.getId(), s.getNome(), s.getCategoria(), nomes);
    }
}

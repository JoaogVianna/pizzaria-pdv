package com.pizzaria.pdv.pedido;

import com.pizzaria.pdv.catalogo.model.Ingrediente;
import com.pizzaria.pdv.catalogo.model.Sabor;
import java.math.BigDecimal;
import java.util.List;

public record ItemPedidoResponse(
        Long id,
        ModoPizza modo,
        String tamanho,
        String borda,
        List<String> sabores,
        List<String> ingredientes,
        int quantidade,
        BigDecimal precoUnitario,
        BigDecimal subtotal,
        String observacao) {

    public static ItemPedidoResponse de(ItemPedido i) {
        return new ItemPedidoResponse(
                i.getId(),
                i.getModo(),
                i.getTamanho().getNome(),
                i.getBorda() == null ? "Sem borda" : i.getBorda().getNome(),
                i.getSabores().stream().map(Sabor::getNome).sorted().toList(),
                i.getIngredientes().stream().map(Ingrediente::getNome).sorted().toList(),
                i.getQuantidade(),
                i.getPrecoUnitario(),
                i.getSubtotal(),
                i.getObservacao());
    }
}

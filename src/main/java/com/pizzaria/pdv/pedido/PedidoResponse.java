package com.pizzaria.pdv.pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long id,
        TipoPedido tipo,
        StatusPedido status,
        String observacao,
        BigDecimal total,
        LocalDateTime criadoEm,
        List<ItemPedidoResponse> itens,
        String clienteNome,
        String clienteTelefone,
        Endereco endereco) {

    public static PedidoResponse de(Pedido p) {
        return new PedidoResponse(
                p.getId(), p.getTipo(), p.getStatus(), p.getObservacao(),
                p.getTotal(), p.getCriadoEm(),
                p.getItens().stream().map(ItemPedidoResponse::de).toList(),
                p.getClienteNome(), p.getClienteTelefone(), p.getEndereco());
    }
}

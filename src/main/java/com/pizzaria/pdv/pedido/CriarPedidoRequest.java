package com.pizzaria.pdv.pedido;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CriarPedidoRequest(
        @NotNull TipoPedido tipo,
        @Size(max = 255) String observacao,
        @NotEmpty List<@Valid ItemPedidoRequest> itens) {
}

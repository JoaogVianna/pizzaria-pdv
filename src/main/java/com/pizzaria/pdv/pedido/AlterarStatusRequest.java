package com.pizzaria.pdv.pedido;

import jakarta.validation.constraints.NotNull;

public record AlterarStatusRequest(@NotNull StatusPedido status) {
}

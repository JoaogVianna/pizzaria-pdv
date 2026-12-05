package com.pizzaria.pdv.pedido;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

// PRONTA usa saborIds; MONTADA usa ingredienteIds. O serviço confere a combinação.
public record ItemPedidoRequest(
        @NotNull ModoPizza modo,
        @NotNull Long tamanhoId,
        Long bordaId,
        List<Long> saborIds,
        List<Long> ingredienteIds,
        @Min(1) int quantidade,
        @Size(max = 255) String observacao) {
}

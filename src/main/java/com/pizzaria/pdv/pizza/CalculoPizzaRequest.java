package com.pizzaria.pdv.pizza;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

// O que o cliente envia. As anotações validam antes de chegar no serviço.
public record CalculoPizzaRequest(
        @NotNull Long tamanhoId,
        Long bordaId,
        @NotEmpty List<Long> saborIds) {
}

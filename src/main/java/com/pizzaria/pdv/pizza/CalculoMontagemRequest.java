package com.pizzaria.pdv.pizza;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CalculoMontagemRequest(
        @NotNull Long tamanhoId,
        Long bordaId,
        @NotEmpty List<Long> ingredienteIds) {
}

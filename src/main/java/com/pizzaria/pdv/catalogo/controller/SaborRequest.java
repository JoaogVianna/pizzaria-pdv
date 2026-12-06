package com.pizzaria.pdv.catalogo.controller;

import com.pizzaria.pdv.catalogo.model.CategoriaSabor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record SaborRequest(
        @NotBlank @Size(max = 60) String nome,
        @NotNull CategoriaSabor categoria,
        @NotEmpty List<Long> ingredienteIds) {
}

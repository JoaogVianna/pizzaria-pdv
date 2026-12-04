package com.pizzaria.pdv.catalogo.controller;

import com.pizzaria.pdv.catalogo.repository.IngredienteRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ingredientes")
public class IngredienteController {

    private final IngredienteRepository repository;

    public IngredienteController(IngredienteRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<IngredienteResponse> listar() {
        return repository.findAll().stream()
                .map(IngredienteResponse::de)
                .toList();
    }
}

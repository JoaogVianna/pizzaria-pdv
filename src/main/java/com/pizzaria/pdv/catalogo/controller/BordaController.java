package com.pizzaria.pdv.catalogo.controller;

import com.pizzaria.pdv.catalogo.repository.BordaRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bordas")
public class BordaController {

    private final BordaRepository repository;

    public BordaController(BordaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<BordaResponse> listar() {
        return repository.findAll().stream()
                .map(BordaResponse::de)
                .toList();
    }
}

package com.pizzaria.pdv.catalogo.controller;

import com.pizzaria.pdv.catalogo.repository.TamanhoRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tamanhos")
public class TamanhoController {

    private final TamanhoRepository repository;

    // O Spring injeta o repository aqui sozinho
    public TamanhoController(TamanhoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<TamanhoResponse> listar() {
        return repository.findAll().stream()
                .map(TamanhoResponse::de)
                .toList();
    }
}

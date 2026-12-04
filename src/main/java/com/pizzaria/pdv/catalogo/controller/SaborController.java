package com.pizzaria.pdv.catalogo.controller;

import com.pizzaria.pdv.catalogo.repository.SaborRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sabores")
public class SaborController {

    private final SaborRepository repository;

    public SaborController(SaborRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<SaborResponse> listar() {
        return repository.findAllByOrderByNome().stream()
                .map(SaborResponse::de)
                .toList();
    }
}

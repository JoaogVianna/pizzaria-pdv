package com.pizzaria.pdv.catalogo.controller;

import com.pizzaria.pdv.catalogo.repository.PrecoSaborRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/precos")
public class PrecoSaborController {

    private final PrecoSaborRepository repository;

    public PrecoSaborController(PrecoSaborRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<PrecoSaborResponse> listar() {
        return repository.findAllByOrderByTamanhoIdAscCategoriaAsc().stream()
                .map(PrecoSaborResponse::de)
                .toList();
    }
}

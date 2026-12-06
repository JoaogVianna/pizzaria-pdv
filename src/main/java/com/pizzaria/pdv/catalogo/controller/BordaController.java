package com.pizzaria.pdv.catalogo.controller;

import com.pizzaria.pdv.catalogo.service.BordaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bordas")
public class BordaController {

    private final BordaService service;

    public BordaController(BordaService service) {
        this.service = service;
    }

    @GetMapping
    public List<BordaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public BordaResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BordaResponse criar(@Valid @RequestBody BordaRequest request) {
        return service.criar(request);
    }

    @PutMapping("/{id}")
    public BordaResponse atualizar(@PathVariable Long id, @Valid @RequestBody BordaRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}

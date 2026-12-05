package com.pizzaria.pdv.caixa;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/caixa")
public class CaixaController {

    private final CaixaService service;

    public CaixaController(CaixaService service) {
        this.service = service;
    }

    @PostMapping("/abrir")
    @ResponseStatus(HttpStatus.CREATED)
    public ResumoCaixaResponse abrir(@Valid @RequestBody AbrirCaixaRequest request) {
        return service.abrir(request);
    }

    @GetMapping("/atual")
    public ResumoCaixaResponse atual() {
        return service.atual();
    }

    @PostMapping("/movimentacoes")
    @ResponseStatus(HttpStatus.CREATED)
    public ResumoCaixaResponse movimentar(@Valid @RequestBody MovimentacaoRequest request) {
        return service.movimentar(request);
    }

    @PostMapping("/fechar")
    public ResumoCaixaResponse fechar(@Valid @RequestBody FecharCaixaRequest request) {
        return service.fechar(request);
    }

    @GetMapping("/{id}")
    public ResumoCaixaResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }
}

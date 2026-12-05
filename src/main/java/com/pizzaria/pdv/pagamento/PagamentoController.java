package com.pizzaria.pdv.pagamento;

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
@RequestMapping("/pedidos/{pedidoId}/pagamentos")
public class PagamentoController {

    private final PagamentoService service;

    public PagamentoController(PagamentoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResumoPagamentoResponse pagar(@PathVariable Long pedidoId,
                                         @Valid @RequestBody PagarRequest request) {
        return service.pagar(pedidoId, request);
    }

    @GetMapping
    public ResumoPagamentoResponse resumo(@PathVariable Long pedidoId) {
        return service.resumo(pedidoId);
    }
}

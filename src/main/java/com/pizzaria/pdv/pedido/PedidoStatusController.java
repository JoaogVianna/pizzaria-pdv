package com.pizzaria.pdv.pedido;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pedidos")
public class PedidoStatusController {

    private final PedidoStatusService service;

    public PedidoStatusController(PedidoStatusService service) {
        this.service = service;
    }

    @PatchMapping("/{id}/status")
    public PedidoResponse alterarStatus(@PathVariable Long id,
                                        @Valid @RequestBody AlterarStatusRequest request) {
        return service.alterarStatus(id, request.status());
    }

    // GET /pedidos                     -> todos, mais recentes primeiro
    // GET /pedidos?status=EM_PREPARO   -> fila daquele status, mais antigos primeiro
    @GetMapping
    public List<PedidoResponse> listar(@RequestParam(required = false) StatusPedido status) {
        return service.listar(status);
    }
}

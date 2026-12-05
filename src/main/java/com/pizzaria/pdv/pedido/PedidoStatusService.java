package com.pizzaria.pdv.pedido;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PedidoStatusService {

    private final PedidoRepository pedidos;

    public PedidoStatusService(PedidoRepository pedidos) {
        this.pedidos = pedidos;
    }

    // Sem pedidos.save(): o pedido é gerenciado dentro da transação, e o JPA
    // grava a mudança de status sozinho ao final (dirty checking).
    @Transactional
    public PedidoResponse alterarStatus(Long id, StatusPedido novo) {
        Pedido pedido = pedidos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pedido não encontrado: " + id));
        pedido.mudarStatus(novo);
        return PedidoResponse.de(pedido);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listar(StatusPedido status) {
        List<Pedido> lista = status == null
                ? pedidos.findAllByOrderByCriadoEmDesc()
                : pedidos.findByStatusOrderByCriadoEmAsc(status);
        return lista.stream().map(PedidoResponse::de).toList();
    }
}

package com.pizzaria.pdv.pedido;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    // Fila da cozinha: o mais antigo primeiro
    List<Pedido> findByStatusOrderByCriadoEmAsc(StatusPedido status);

    // Visão geral: o mais recente primeiro
    List<Pedido> findAllByOrderByCriadoEmDesc();
}

package com.pizzaria.pdv.pagamento;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {

    List<Pagamento> findByPedidoIdOrderByPagoEmAsc(Long pedidoId);

    List<Pagamento> findByCaixaId(Long caixaId);
}

package com.pizzaria.pdv.caixa;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimentacaoCaixaRepository extends JpaRepository<MovimentacaoCaixa, Long> {

    List<MovimentacaoCaixa> findByCaixaIdOrderByCriadoEmAsc(Long caixaId);
}

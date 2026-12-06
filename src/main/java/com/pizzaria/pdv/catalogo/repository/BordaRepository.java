package com.pizzaria.pdv.catalogo.repository;

import com.pizzaria.pdv.catalogo.model.Borda;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BordaRepository extends JpaRepository<Borda, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    // Na edição, a própria borda não conta como "nome repetido"
    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}

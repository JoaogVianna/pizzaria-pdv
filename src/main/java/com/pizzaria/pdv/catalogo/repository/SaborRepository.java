package com.pizzaria.pdv.catalogo.repository;

import com.pizzaria.pdv.catalogo.model.Sabor;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SaborRepository extends JpaRepository<Sabor, Long> {

    @EntityGraph(attributePaths = "ingredientes")
    List<Sabor> findAllByOrderByNome();

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}

package com.pizzaria.pdv.catalogo.repository;

import com.pizzaria.pdv.catalogo.model.Sabor;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SaborRepository extends JpaRepository<Sabor, Long> {

    // O Spring monta a consulta pelo nome do método: todos, ordenados por nome.
    // @EntityGraph traz os ingredientes JUNTO, numa consulta só.
    // Sem isso, o controller tentaria ler os ingredientes depois que a conexão
    // já fechou (open-in-view é false) e estouraria LazyInitializationException.
    @EntityGraph(attributePaths = "ingredientes")
    List<Sabor> findAllByOrderByNome();
}

package com.pizzaria.pdv.catalogo.repository;

import com.pizzaria.pdv.catalogo.model.CategoriaSabor;
import com.pizzaria.pdv.catalogo.model.PrecoSabor;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrecoSaborRepository extends JpaRepository<PrecoSabor, Long> {

    // Traz o tamanho junto, para o controller poder ler o nome sem erro de lazy
    @EntityGraph(attributePaths = "tamanho")
    List<PrecoSabor> findAllByOrderByTamanhoIdAscCategoriaAsc();

    // Vai servir para calcular o preço de uma pizza: tamanho + categoria => preço
    Optional<PrecoSabor> findByTamanhoIdAndCategoria(Long tamanhoId, CategoriaSabor categoria);
}

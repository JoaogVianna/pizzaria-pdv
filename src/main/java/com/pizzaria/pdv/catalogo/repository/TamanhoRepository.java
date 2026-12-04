package com.pizzaria.pdv.catalogo.repository;

import com.pizzaria.pdv.catalogo.model.Tamanho;
import org.springframework.data.jpa.repository.JpaRepository;

// Só a interface: o Spring Data gera a implementação sozinho.
// JpaRepository<Tamanho, Long> = entidade + tipo do id.
// Já vêm prontos: findAll(), findById(), save(), deleteById()...
public interface TamanhoRepository extends JpaRepository<Tamanho, Long> {
}

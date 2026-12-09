package com.pizzaria.pdv.pedido;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Size;

// @Embeddable: não é uma tabela própria, as colunas ficam dentro de "pedido".
// O mesmo record serve para entrada (request), saída (response) e banco.
@Embeddable
public record Endereco(
        @Size(max = 9) String cep,
        @Size(max = 150) String logradouro,
        @Size(max = 20) String numero,
        @Size(max = 100) String complemento,
        @Size(max = 80) String bairro,
        @Size(max = 80) String cidade,
        @Size(max = 2) String uf) {

    public boolean completo() {
        return preenchido(logradouro) && preenchido(numero) && preenchido(bairro)
                && preenchido(cidade) && uf != null && uf.trim().length() == 2;
    }

    // Guarda o CEP só com números e a UF em maiúsculas
    public Endereco normalizado() {
        String cepNumeros = cep == null ? null : cep.replaceAll("\\D", "");
        return new Endereco(
                cepNumeros == null || cepNumeros.isEmpty() ? null : cepNumeros,
                limpar(logradouro), limpar(numero), limpar(complemento),
                limpar(bairro), limpar(cidade),
                uf == null ? null : uf.trim().toUpperCase());
    }

    private static boolean preenchido(String s) {
        return s != null && !s.isBlank();
    }

    private static String limpar(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}

package com.pizzaria.pdv.pizza;

// Lançada quando o pedido viola uma regra (ex.: sabores demais para o tamanho)
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}

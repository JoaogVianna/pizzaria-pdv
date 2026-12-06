package com.pizzaria.front;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.concurrent.CompletionException;

public final class Util {

    private Util() {
    }

    public static String dinheiro(BigDecimal valor) {
        return String.format(Locale.of("pt", "BR"), "R$ %,.2f", valor);
    }

    // Erros que passam por CompletableFuture vêm embrulhados em CompletionException
    public static String textoDoErro(Throwable erro) {
        Throwable causa = (erro instanceof CompletionException && erro.getCause() != null)
                ? erro.getCause() : erro;
        return causa.getMessage();
    }

    // Aceita "100", "100.50" e "100,50"
    public static BigDecimal lerValor(String texto) {
        try {
            return new BigDecimal(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor inválido: digite só números, ex.: 100 ou 100,50");
        }
    }
}

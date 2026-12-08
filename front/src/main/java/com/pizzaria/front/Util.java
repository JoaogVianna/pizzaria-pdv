package com.pizzaria.front;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.application.Platform;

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

    // Roda a chamada fora da thread da interface; o resultado (ou o erro) volta pra ela
    public static void executar(Supplier<JsonNode> chamada,
                                Consumer<JsonNode> aoConcluir,
                                Consumer<String> aoFalhar) {
        CompletableFuture
                .supplyAsync(chamada)
                .thenAccept(resposta -> Platform.runLater(() -> aoConcluir.accept(resposta)))
                .exceptionally(erro -> {
                    Platform.runLater(() -> aoFalhar.accept(textoDoErro(erro)));
                    return null;
                });
    }
}

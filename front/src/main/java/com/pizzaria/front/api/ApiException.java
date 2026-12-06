package com.pizzaria.front.api;

// Erro devolvido pela API (ou falha de conexão, com status 0)
public class ApiException extends RuntimeException {

    private final int status;

    public ApiException(int status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}

package com.pizzaria.front.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ApiClient {

    private static final String BASE = "http://localhost:8081";

    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public JsonNode get(String caminho) {
        return enviar("GET", caminho, null);
    }

    public JsonNode post(String caminho, Object corpo) {
        return enviar("POST", caminho, corpo);
    }

    public JsonNode put(String caminho, Object corpo) {
        return enviar("PUT", caminho, corpo);
    }

    public JsonNode patch(String caminho, Object corpo) {
        return enviar("PATCH", caminho, corpo);
    }

    public JsonNode delete(String caminho) {
        return enviar("DELETE", caminho, null);
    }

    private JsonNode enviar(String metodo, String caminho, Object corpo) {
        try {
            HttpRequest.BodyPublisher conteudo = corpo == null
                    ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(corpo));

            HttpRequest requisicao = HttpRequest.newBuilder(URI.create(BASE + caminho))
                    .header("Content-Type", "application/json")
                    .method(metodo, conteudo)
                    .build();

            HttpResponse<String> resposta = http.send(requisicao, HttpResponse.BodyHandlers.ofString());
            String texto = resposta.body();
            JsonNode json = (texto == null || texto.isBlank()) ? null : mapper.readTree(texto);

            if (resposta.statusCode() >= 400) {
                throw new ApiException(resposta.statusCode(), extrairMensagem(json, resposta.statusCode()));
            }
            return json;
        } catch (IOException e) {
            throw new ApiException(0,
                    "Não consegui falar com a API (" + BASE + "). O back-end está rodando?");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(0, "Requisição interrompida");
        }
    }

    // As nossas regras de negócio vêm em "detail"; os outros erros só têm "error"
    private String extrairMensagem(JsonNode json, int status) {
        if (json != null) {
            if (json.hasNonNull("detail")) {
                return json.get("detail").asText();
            }
            if (json.hasNonNull("error")) {
                return json.get("error").asText();
            }
        }
        return "Erro " + status;
    }
}

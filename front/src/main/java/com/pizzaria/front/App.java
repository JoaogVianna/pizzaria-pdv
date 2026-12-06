package com.pizzaria.front;

import com.fasterxml.jackson.databind.JsonNode;
import com.pizzaria.front.api.ApiClient;
import com.pizzaria.front.api.ApiException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {

    private final ApiClient api = new ApiClient();

    private final Label status = new Label("Conectando...");
    private final ListView<String> listaTamanhos = new ListView<>();
    private final ListView<String> listaSabores = new ListView<>();

    // Tudo que a aba de catálogo precisa, buscado de uma vez
    private record Dados(List<String> tamanhos, List<String> sabores, String caixa) {
    }

    @Override
    public void start(Stage stage) {
        Tab abaVenda = new Tab("Venda", new VendaView(api).getNode());
        Tab abaCatalogo = new Tab("Catálogo", construirCatalogo());
        abaVenda.setClosable(false);
        abaCatalogo.setClosable(false);

        stage.setTitle("Pizzaria PDV");
        stage.setScene(new Scene(new TabPane(abaVenda, abaCatalogo), 1100, 700));
        stage.show();

        carregar();
    }

    private BorderPane construirCatalogo() {
        Button atualizar = new Button("Atualizar");
        atualizar.setOnAction(e -> carregar());

        Label titulo = new Label("Pizzaria PDV");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        HBox topo = new HBox(16, titulo, status);
        topo.setPadding(new Insets(0, 0, 12, 0));

        VBox colunaTamanhos = new VBox(6, new Label("Tamanhos"), listaTamanhos);
        VBox colunaSabores = new VBox(6, new Label("Sabores"), listaSabores);
        VBox.setVgrow(listaTamanhos, Priority.ALWAYS);
        VBox.setVgrow(listaSabores, Priority.ALWAYS);
        HBox.setHgrow(colunaTamanhos, Priority.ALWAYS);
        HBox.setHgrow(colunaSabores, Priority.ALWAYS);
        HBox centro = new HBox(12, colunaTamanhos, colunaSabores);

        HBox rodape = new HBox(atualizar);
        rodape.setPadding(new Insets(12, 0, 0, 0));

        BorderPane raiz = new BorderPane();
        raiz.setPadding(new Insets(16));
        raiz.setTop(topo);
        raiz.setCenter(centro);
        raiz.setBottom(rodape);
        return raiz;
    }

    // REGRA DE OURO do JavaFX: a tela só pode ser mexida pela thread da interface.
    // Chamada de rede é lenta e trava a janela se rodar nela. Então:
    // 1) busca os dados em outra thread (supplyAsync)
    // 2) volta pra thread da interface pra mostrar (Platform.runLater)
    private void carregar() {
        status.setText("Carregando...");
        CompletableFuture
                .supplyAsync(this::buscarDados)
                .thenAccept(dados -> Platform.runLater(() -> mostrar(dados)))
                .exceptionally(erro -> {
                    Platform.runLater(() -> status.setText("Erro: " + mensagem(erro)));
                    return null;
                });
    }

    private Dados buscarDados() {
        List<String> tamanhos = new ArrayList<>();
        for (JsonNode t : api.get("/tamanhos")) {
            tamanhos.add(t.get("nome").asText() + " - " + t.get("fatias").asInt()
                    + " fatias, até " + t.get("maxSabores").asInt() + " sabores");
        }

        List<String> sabores = new ArrayList<>();
        for (JsonNode s : api.get("/sabores")) {
            List<String> ingredientes = new ArrayList<>();
            for (JsonNode i : s.get("ingredientes")) {
                ingredientes.add(i.asText());
            }
            sabores.add(s.get("nome").asText() + " [" + s.get("categoria").asText() + "]  "
                    + String.join(", ", ingredientes));
        }

        return new Dados(tamanhos, sabores, situacaoDoCaixa());
    }

    // GET /caixa/atual devolve 404 quando não há caixa aberto: isso não é erro aqui
    private String situacaoDoCaixa() {
        try {
            JsonNode caixa = api.get("/caixa/atual");
            return "Caixa ABERTO (" + caixa.get("operador").asText() + ")";
        } catch (ApiException e) {
            if (e.getStatus() == 404) {
                return "Caixa FECHADO";
            }
            throw e;
        }
    }

    private void mostrar(Dados dados) {
        listaTamanhos.getItems().setAll(dados.tamanhos());
        listaSabores.getItems().setAll(dados.sabores());
        status.setText("API conectada  |  " + dados.caixa());
    }

    // Erros que passam por CompletableFuture vêm embrulhados em CompletionException
    private String mensagem(Throwable erro) {
        Throwable causa = (erro instanceof CompletionException && erro.getCause() != null)
                ? erro.getCause() : erro;
        return causa.getMessage();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

package com.pizzaria.front;

import com.fasterxml.jackson.databind.JsonNode;
import com.pizzaria.front.api.ApiClient;
import com.pizzaria.front.api.ApiException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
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
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

public class App extends Application {

    private final ApiClient api = new ApiClient();

    // indicadores da faixa de cima
    private final Label pillApi = new Label("API: conectando...");
    private final Circle indicadorApi = new Circle(4);
    private final Label pillCaixa = new Label("Caixa: ...");

    // aba de catálogo
    private final Label avisoCatalogo = new Label();
    private final ListView<String> listaTamanhos = new ListView<>();
    private final ListView<String> listaSabores = new ListView<>();

    private record Dados(List<String> tamanhos, List<String> sabores) {
    }

    @Override
    public void start(Stage stage) {
        VendaView venda = new VendaView(api);
        PedidosView pedidos = new PedidosView(api, getHostServices());
        CaixaView caixa = new CaixaView(api);

        Tab abaVenda = new Tab("Venda", venda.getNode());
        Tab abaPedidos = new Tab("Pedidos", pedidos.getNode());
        Tab abaCaixa = new Tab("Caixa", caixa.getNode());
        Tab abaCatalogo = new Tab("Catálogo", construirCatalogo());
        for (Tab aba : List.of(abaVenda, abaPedidos, abaCaixa, abaCatalogo)) {
            aba.setClosable(false);
        }

        TabPane abas = new TabPane(abaVenda, abaPedidos, abaCaixa, abaCatalogo);
        abas.getSelectionModel().selectedItemProperty().addListener((o, antes, depois) -> {
            if (depois == abaCaixa) {
                caixa.recarregar();
            } else if (depois == abaPedidos) {
                pedidos.carregar();
            }
            atualizarStatus();
        });

        BorderPane janela = new BorderPane();
        janela.setTop(montarCabecalho());
        janela.setCenter(abas);

        Scene cena = new Scene(janela, 1180, 760);
        cena.getStylesheets().add(getClass().getResource("/estilo.css").toExternalForm());

        stage.setTitle("Pizzaria PDV");
        stage.setMinWidth(1000);
        stage.setMinHeight(640);
        stage.setScene(cena);
        stage.show();

        carregar();
        atualizarStatus();

        // Reconfere API e caixa a cada 10 segundos
        Timeline relogio = new Timeline(new KeyFrame(Duration.seconds(10), e -> atualizarStatus()));
        relogio.setCycleCount(Timeline.INDEFINITE);
        relogio.play();
    }

    // ---------- faixa do topo ----------

    private HBox montarCabecalho() {
        Label marca = new Label("Pizzaria PDV");
        marca.getStyleClass().add("marca");
        Region divisor = new Region();
        divisor.getStyleClass().add("divisor-vertical");
        pillApi.getStyleClass().add("pill-texto");
        indicadorApi.getStyleClass().add("indicador-alerta");
        pillCaixa.getStyleClass().addAll("pill", "pill-alerta");

        HBox api = new HBox(8, indicadorApi, pillApi);
        api.getStyleClass().addAll("pill", "pill-alerta");
        HBox cabecalho = new HBox(16, marca, divisor, api, pillCaixa);
        cabecalho.getStyleClass().add("cabecalho");
        return cabecalho;
    }

    private void atualizarStatus() {
        Util.executar(this::caixaAtual, caixa -> {
            pillApi.setText("API conectada");
            trocarEstilo(pillApi, "pill-ok");
            if (caixa == null) {
                pillCaixa.setText("Caixa FECHADO");
                trocarEstilo(pillCaixa, "pill-alerta");
            } else {
                pillCaixa.setText("Caixa ABERTO - " + caixa.get("operador").asText());
                trocarEstilo(pillCaixa, "pill-ok");
            }
        }, texto -> {
            pillApi.setText("API desconectada");
            trocarEstilo(pillApi, "pill-erro");
            pillCaixa.setText("Caixa: ?");
            trocarEstilo(pillCaixa, "pill-alerta");
        });
    }

    // 404 quer dizer "não há caixa aberto": devolve null em vez de dar erro
    private JsonNode caixaAtual() {
        try {
            return api.get("/caixa/atual");
        } catch (ApiException e) {
            if (e.getStatus() == 404) {
                return null;
            }
            throw e;
        }
    }

    private void trocarEstilo(Label label, String estilo) {
        label.getStyleClass().removeAll("pill-ok", "pill-alerta", "pill-erro");
        if (label == pillApi) {
            HBox pill = (HBox) label.getParent();
            pill.getStyleClass().removeAll("pill-ok", "pill-alerta", "pill-erro");
            pill.getStyleClass().add(estilo);
            indicadorApi.getStyleClass().removeAll("indicador-ok", "indicador-alerta", "indicador-erro");
            indicadorApi.getStyleClass().add(estilo.replace("pill-", "indicador-"));
        } else {
            label.getStyleClass().add(estilo);
        }
    }

    // ---------- aba de catálogo ----------

    private BorderPane construirCatalogo() {
        Button atualizar = new Button("Atualizar");
        atualizar.setOnAction(e -> carregar());

        VBox colunaTamanhos = new VBox(12, titulo("Tamanhos"), listaTamanhos);
        VBox colunaSabores = new VBox(12, titulo("Sabores"), listaSabores);
        colunaTamanhos.getStyleClass().add("card-painel");
        colunaSabores.getStyleClass().add("card-painel");
        VBox.setVgrow(listaTamanhos, Priority.ALWAYS);
        VBox.setVgrow(listaSabores, Priority.ALWAYS);
        HBox.setHgrow(colunaTamanhos, Priority.ALWAYS);
        HBox.setHgrow(colunaSabores, Priority.ALWAYS);
        HBox centro = new HBox(16, colunaTamanhos, colunaSabores);

        HBox rodape = new HBox(12, atualizar, avisoCatalogo);
        rodape.setPadding(new Insets(12, 0, 0, 0));

        BorderPane raiz = new BorderPane();
        raiz.setPadding(new Insets(16));
        raiz.setCenter(centro);
        raiz.setBottom(rodape);
        return raiz;
    }

    private void carregar() {
        avisoCatalogo.setText("Carregando...");
        CompletableFuture
                .supplyAsync(this::buscarDados)
                .thenAccept(dados -> Platform.runLater(() -> mostrar(dados)))
                .exceptionally(erro -> {
                    Platform.runLater(() -> avisoCatalogo.setText("Erro: " + Util.textoDoErro(erro)));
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
        return new Dados(tamanhos, sabores);
    }

    private void mostrar(Dados dados) {
        listaTamanhos.getItems().setAll(dados.tamanhos());
        listaSabores.getItems().setAll(dados.sabores());
        avisoCatalogo.setText("");
    }

    private static Label titulo(String texto) {
        Label label = new Label(texto);
        label.getStyleClass().add("titulo-secao");
        return label;
    }

    public static void main(String[] args) {
        launch(args);
    }
}

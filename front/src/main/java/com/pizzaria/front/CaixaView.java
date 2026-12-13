package com.pizzaria.front;

import static com.pizzaria.front.Util.dinheiro;
import static com.pizzaria.front.Util.textoDoErro;

import com.fasterxml.jackson.databind.JsonNode;
import com.pizzaria.front.api.ApiClient;
import com.pizzaria.front.api.ApiException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class CaixaView {

    private final ApiClient api;
    private final BorderPane raiz = new BorderPane();

    private final Label situacao = new Label("Carregando...");
    private final Label mensagem = new Label();

    // painel mostrado quando NÃO há caixa aberto
    private final VBox painelFechado = new VBox(8);
    private final TextField campoOperador = new TextField();
    private final TextField campoValorInicial = new TextField("100,00");
    private final Button botaoAbrir = new Button("Abrir caixa");

    
    private final HBox painelAberto = new HBox(24);
    private final Label resumo = new Label();
    private final ListView<String> movimentacoes = new ListView<>();
    private final ComboBox<String> comboTipo = new ComboBox<>();
    private final TextField campoValorMov = new TextField();
    private final TextField campoMotivo = new TextField();
    private final Button botaoMovimentar = new Button("Registrar");
    private final TextField campoContado = new TextField();
    private final Button botaoFechar = new Button("Fechar caixa");

    public CaixaView(ApiClient api) {
        this.api = api;
        montarTela();
        botaoAbrir.setOnAction(e -> abrir());
        botaoMovimentar.setOnAction(e -> movimentar());
        botaoFechar.setOnAction(e -> fechar());
        recarregar();
    }

    public Node getNode() {
        return raiz;
    }

    private void montarTela() {
        campoOperador.setPromptText("Nome do operador");
        campoOperador.setMaxWidth(260);
        campoValorInicial.setMaxWidth(160);
        painelFechado.getStyleClass().add("card-caixa-acao");
        Label rotuloOperador = new Label("Operador");
        Label rotuloInicial = new Label("Valor inicial (fundo de troco)");
        rotuloOperador.getStyleClass().add("rotulo");
        rotuloInicial.getStyleClass().add("rotulo");
        painelFechado.getChildren().addAll(
                titulo("Abrir caixa"),
                rotuloOperador, campoOperador,
                rotuloInicial, campoValorInicial,
                botaoAbrir);

        comboTipo.getItems().setAll("SANGRIA", "SUPRIMENTO");
        comboTipo.getSelectionModel().selectFirst();
        campoValorMov.setPromptText("Valor");
        campoMotivo.setPromptText("Motivo");
        campoContado.setPromptText("Dinheiro contado");

        resumo.getStyleClass().add("card-caixa-resumo");
        movimentacoes.getStyleClass().add("card-caixa-movimentos");
        VBox esquerda = new VBox(16,
                titulo("Resumo do caixa"), resumo,
                titulo("Movimentações"), movimentacoes);
        esquerda.getStyleClass().add("card-caixa-coluna");
        VBox.setVgrow(movimentacoes, Priority.ALWAYS);
        HBox.setHgrow(esquerda, Priority.ALWAYS);

        VBox cartaoMovimentacao = new VBox(12,
                titulo("Sangria / suprimento"),
                comboTipo, campoValorMov, campoMotivo, botaoMovimentar);
        cartaoMovimentacao.getStyleClass().add("card-caixa-acao");
        Label perguntaFechamento = new Label("Quanto tem de dinheiro na gaveta?");
        perguntaFechamento.getStyleClass().add("subtitulo");
        VBox cartaoFechamento = new VBox(12,
                titulo("Fechar o caixa"), perguntaFechamento, campoContado, botaoFechar);
        cartaoFechamento.getStyleClass().add("card-caixa-acao");
        VBox direita = new VBox(16, cartaoMovimentacao, cartaoFechamento);
        direita.setPrefWidth(320);

        painelAberto.getChildren().addAll(esquerda, direita);
        painelAberto.setVisible(false);
        painelAberto.setManaged(false);

        situacao.getStyleClass().add("titulo-secao");
        mensagem.setWrapText(true);

        VBox centro = new VBox(12, painelFechado, painelAberto, mensagem);
        VBox.setVgrow(painelAberto, Priority.ALWAYS);

        raiz.setPadding(new Insets(16));
        raiz.setTop(situacao);
        BorderPane.setMargin(centro, new Insets(12, 0, 0, 0));
        raiz.setCenter(centro);
    }

    // Chamada pela janela principal sempre que a aba Caixa é aberta
    public void recarregar() {
        CompletableFuture
                .supplyAsync(this::buscarCaixaAtual)
                .thenAccept(caixa -> Platform.runLater(() -> {
                    if (caixa == null) {
                        mostrarFechado();
                    } else {
                        mostrarAberto(caixa);
                    }
                }))
                .exceptionally(erro -> {
                    Platform.runLater(() -> erro(textoDoErro(erro)));
                    return null;
                });
    }

    // 404 quer dizer "não há caixa aberto": devolve null em vez de dar erro
    private JsonNode buscarCaixaAtual() {
        try {
            return api.get("/caixa/atual");
        } catch (ApiException e) {
            if (e.getStatus() == 404) {
                return null;
            }
            throw e;
        }
    }

    // ---------- ações ----------

    private void abrir() {
        String operador = campoOperador.getText().trim();
        if (operador.isEmpty()) {
            erro("Digite o nome do operador");
            return;
        }
        BigDecimal inicial;
        try {
            inicial = Util.lerValor(campoValorInicial.getText());
        } catch (IllegalArgumentException e) {
            erro(e.getMessage());
            return;
        }

        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("operador", operador);
        corpo.put("valorInicial", inicial);
        executar(() -> api.post("/caixa/abrir", corpo), caixa -> {
            info("Caixa aberto");
            mostrarAberto(caixa);
        });
    }

    private void movimentar() {
        String motivo = campoMotivo.getText().trim();
        if (motivo.isEmpty()) {
            erro("Digite o motivo");
            return;
        }
        BigDecimal valor;
        try {
            valor = Util.lerValor(campoValorMov.getText());
        } catch (IllegalArgumentException e) {
            erro(e.getMessage());
            return;
        }

        String tipo = comboTipo.getValue();
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("tipo", tipo);
        corpo.put("valor", valor);
        corpo.put("motivo", motivo);
        executar(() -> api.post("/caixa/movimentacoes", corpo), caixa -> {
            campoValorMov.clear();
            campoMotivo.clear();
            info(tipo + " registrada");
            mostrarAberto(caixa);
        });
    }

    private void fechar() {
        BigDecimal contado;
        try {
            contado = Util.lerValor(campoContado.getText());
        } catch (IllegalArgumentException e) {
            erro(e.getMessage());
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION,
                "Fechar o caixa contando " + dinheiro(contado) + " em dinheiro?",
                ButtonType.OK, ButtonType.CANCEL);
        confirmacao.setHeaderText(null);
        if (confirmacao.showAndWait().filter(b -> b == ButtonType.OK).isEmpty()) {
            return;
        }

        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("valorContado", contado);
        executar(() -> api.post("/caixa/fechar", corpo), caixa -> {
            BigDecimal esperado = caixa.get("valorEsperadoEmDinheiro").decimalValue();
            BigDecimal contadoFinal = caixa.get("valorContado").decimalValue();
            BigDecimal diferenca = caixa.get("diferenca").decimalValue();
            String resultado = diferenca.signum() == 0
                    ? "o caixa confere"
                    : diferenca.signum() < 0
                            ? "faltaram " + dinheiro(diferenca.abs())
                            : "sobraram " + dinheiro(diferenca);
            mostrarFechado();
            info("Caixa fechado. Esperado " + dinheiro(esperado) + ", contado "
                    + dinheiro(contadoFinal) + ": " + resultado + ".");
        });
    }

    // Roda a chamada fora da thread da interface e, se der certo, volta pra ela
    private void executar(Supplier<JsonNode> chamada, Consumer<JsonNode> aoConcluir) {
        CompletableFuture
                .supplyAsync(chamada)
                .thenAccept(resposta -> Platform.runLater(() -> aoConcluir.accept(resposta)))
                .exceptionally(erro -> {
                    Platform.runLater(() -> erro(textoDoErro(erro)));
                    return null;
                });
    }

    // ---------- o que aparece na tela ----------

    private void mostrarFechado() {
        situacao.setText("Caixa FECHADO");
        situacao.getStyleClass().removeAll("caixa-aberto", "caixa-fechado");
        situacao.getStyleClass().add("caixa-fechado");
        campoContado.clear();
        painelAberto.setVisible(false);
        painelAberto.setManaged(false);
        painelFechado.setVisible(true);
        painelFechado.setManaged(true);
    }

    private void mostrarAberto(JsonNode c) {
        situacao.setText("Caixa ABERTO - " + c.get("operador").asText());
        situacao.getStyleClass().removeAll("caixa-aberto", "caixa-fechado");
        situacao.getStyleClass().add("caixa-aberto");
        painelFechado.setVisible(false);
        painelFechado.setManaged(false);
        painelAberto.setVisible(true);
        painelAberto.setManaged(true);

        StringBuilder texto = new StringBuilder();
        texto.append("Aberto em: ").append(data(c.get("abertoEm"))).append('\n');
        texto.append("Valor inicial: ").append(dinheiro(c.get("valorInicial").decimalValue())).append("\n\n");
        texto.append("Recebido por forma de pagamento:\n");
        for (Map.Entry<String, JsonNode> forma : c.get("totalPorForma").properties()) {
            texto.append("   ").append(forma.getKey().replace('_', ' ')).append(": ")
                    .append(dinheiro(forma.getValue().decimalValue())).append('\n');
        }
        texto.append("Total recebido: ").append(dinheiro(c.get("totalRecebido").decimalValue())).append('\n');
        texto.append("Suprimentos: ").append(dinheiro(c.get("suprimentos").decimalValue())).append('\n');
        texto.append("Sangrias: ").append(dinheiro(c.get("sangrias").decimalValue())).append("\n\n");
        texto.append("Dinheiro esperado na gaveta: ")
                .append(dinheiro(c.get("valorEsperadoEmDinheiro").decimalValue()));
        resumo.setText(texto.toString());

        movimentacoes.getItems().clear();
        for (JsonNode m : c.get("movimentacoes")) {
            movimentacoes.getItems().add(m.get("tipo").asText() + "   "
                    + dinheiro(m.get("valor").decimalValue()) + "   - " + m.get("motivo").asText());
        }
    }

    private void info(String texto) {
        mensagem.setText(texto);
        mensagem.getStyleClass().removeAll("mensagem-ok", "mensagem-erro");
        mensagem.getStyleClass().add("mensagem-ok");
    }

    private void erro(String texto) {
        mensagem.setText(texto);
        mensagem.getStyleClass().removeAll("mensagem-ok", "mensagem-erro");
        mensagem.getStyleClass().add("mensagem-erro");
    }

    private static String data(JsonNode no) {
        String texto = no.asText().replace('T', ' ');
        return texto.length() > 16 ? texto.substring(0, 16) : texto;
    }

    private static Label titulo(String texto) {
        Label label = new Label(texto);
        label.getStyleClass().add("titulo-secao");
        return label;
    }
}

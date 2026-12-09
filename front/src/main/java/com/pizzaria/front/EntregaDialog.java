package com.pizzaria.front;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/** Janela que pede cliente e endereço do delivery. O CEP preenche o resto sozinho. */
public final class EntregaDialog {

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).build();
    private static final ObjectMapper JSON = new ObjectMapper();

    private EntregaDialog() {}

    public static Optional<Map<String, Object>> pedir() {
        Dialog<Map<String, Object>> dialogo = new Dialog<>();
        dialogo.setTitle("Dados da entrega");
        dialogo.setHeaderText("Pedido para entrega: informe o cliente e o endereço");
        dialogo.getDialogPane().getStylesheets()
                .add(EntregaDialog.class.getResource("/estilo.css").toExternalForm());
        ButtonType confirmar = new ButtonType("Confirmar", ButtonBar.ButtonData.OK_DONE);
        dialogo.getDialogPane().getButtonTypes().addAll(confirmar, ButtonType.CANCEL);

        TextField nome = new TextField();
        TextField telefone = new TextField();
        telefone.setPromptText("(11) 91234-5678");
        TextField cep = new TextField();
        cep.setPromptText("00000-000 (preenche o resto sozinho)");
        TextField rua = new TextField();
        TextField numero = new TextField();
        numero.setPrefWidth(110);
        TextField complemento = new TextField();
        complemento.setPromptText("Apto, bloco... (opcional)");
        TextField bairro = new TextField();
        TextField cidade = new TextField();
        TextField uf = new TextField();
        uf.setPrefWidth(70);
        uf.textProperty().addListener((o, antes, depois) -> {
            if (depois.length() > 2) {
                uf.setText(depois.substring(0, 2));
            }
        });

        Label aviso = new Label();
        aviso.setWrapText(true);

        cep.textProperty().addListener((o, antes, depois) -> {
            String digitos = depois.replaceAll("\\D", "");
            if (digitos.length() != 8) {
                return;
            }
            aviso.setStyle("");
            aviso.setText("Buscando CEP...");
            CompletableFuture.supplyAsync(() -> {
                try {
                    return consultar(digitos);
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
            }).whenComplete((achado, erro) -> Platform.runLater(() -> {
                if (!digitos.equals(cep.getText().replaceAll("\\D", ""))) {
                    return;
                }
                if (erro != null) {
                    aviso.setStyle("-fx-text-fill: #b00020;");
                    aviso.setText("Não consegui consultar o CEP. Preencha o endereço na mão.");
                } else if (achado == null) {
                    aviso.setStyle("-fx-text-fill: #b00020;");
                    aviso.setText("CEP não encontrado. Preencha o endereço na mão.");
                } else {
                    rua.setText(achado[0]);
                    bairro.setText(achado[1]);
                    cidade.setText(achado[2]);
                    uf.setText(achado[3]);
                    aviso.setStyle("-fx-text-fill: #1b5e20;");
                    aviso.setText("Endereço preenchido. Falta só o número.");
                    numero.requestFocus();
                }
            }));
        });

        HBox linhaNumero = new HBox(10, numero, complemento);
        HBox.setHgrow(complemento, Priority.ALWAYS);
        HBox linhaCidade = new HBox(10, cidade, uf);
        HBox.setHgrow(cidade, Priority.ALWAYS);

        GridPane grade = new GridPane();
        grade.setHgap(12);
        grade.setVgap(10);
        grade.setPadding(new Insets(16));
        String[] rotulos = {"Nome", "Telefone", "CEP", "Rua", "Número", "Bairro", "Cidade / UF"};
        javafx.scene.Node[] campos = {nome, telefone, cep, rua, linhaNumero, bairro, linhaCidade};
        for (int i = 0; i < rotulos.length; i++) {
            Label rotulo = new Label(rotulos[i]);
            rotulo.getStyleClass().add("rotulo");
            grade.add(rotulo, 0, i);
            grade.add(campos[i], 1, i);
            GridPane.setHgrow(campos[i], Priority.ALWAYS);
        }
        grade.add(aviso, 1, rotulos.length);
        grade.setPrefWidth(520);
        dialogo.getDialogPane().setContent(grade);

        Button botaoOk = (Button) dialogo.getDialogPane().lookupButton(confirmar);
        botaoOk.addEventFilter(ActionEvent.ACTION, ev -> {
            String problema = null;
            if (nome.getText().isBlank()) {
                problema = "Informe o nome do cliente";
            } else if (telefone.getText().replaceAll("\\D", "").length() < 10) {
                problema = "Telefone inválido (DDD + número)";
            } else if (rua.getText().isBlank() || numero.getText().isBlank()
                    || bairro.getText().isBlank() || cidade.getText().isBlank()
                    || uf.getText().trim().length() != 2) {
                problema = "Preencha rua, número, bairro, cidade e UF";
            }
            if (problema != null) {
                aviso.setStyle("-fx-text-fill: #b00020;");
                aviso.setText(problema);
                ev.consume();
            }
        });

        dialogo.setResultConverter(botao -> {
            if (botao != confirmar) {
                return null;
            }
            Map<String, Object> endereco = new LinkedHashMap<>();
            endereco.put("cep", cep.getText().trim());
            endereco.put("logradouro", rua.getText().trim());
            endereco.put("numero", numero.getText().trim());
            endereco.put("complemento", complemento.getText().trim());
            endereco.put("bairro", bairro.getText().trim());
            endereco.put("cidade", cidade.getText().trim());
            endereco.put("uf", uf.getText().trim());
            Map<String, Object> dados = new LinkedHashMap<>();
            dados.put("clienteNome", nome.getText().trim());
            dados.put("clienteTelefone", telefone.getText().trim());
            dados.put("endereco", endereco);
            return dados;
        });

        Platform.runLater(nome::requestFocus);
        return dialogo.showAndWait();
    }

    // Devolve {rua, bairro, cidade, uf}, ou null se o CEP não existe
    private static String[] consultar(String cep) throws IOException, InterruptedException {
        try {
            JsonNode n = pegar("https://viacep.com.br/ws/" + cep + "/json/");
            if (n == null || n.has("erro")) {
                return null;
            }
            return new String[] {n.path("logradouro").asText(), n.path("bairro").asText(),
                    n.path("localidade").asText(), n.path("uf").asText()};
        } catch (IOException e) {
            JsonNode n = pegar("https://brasilapi.com.br/api/cep/v1/" + cep);
            if (n == null) {
                return null;
            }
            return new String[] {n.path("street").asText(), n.path("neighborhood").asText(),
                    n.path("city").asText(), n.path("state").asText()};
        }
    }

    private static JsonNode pegar(String url) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(6)).header("Accept", "application/json").GET().build();
        HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() == 404 || resp.statusCode() == 400) {
            return null;
        }
        if (resp.statusCode() != 200) {
            throw new IOException("HTTP " + resp.statusCode());
        }
        return JSON.readTree(resp.body());
    }
}

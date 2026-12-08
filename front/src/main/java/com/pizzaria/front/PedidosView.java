package com.pizzaria.front;

import static com.pizzaria.front.Util.dinheiro;

import com.fasterxml.jackson.databind.JsonNode;
import com.pizzaria.front.api.ApiClient;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class PedidosView {

    // Uma linha da lista: guarda o JSON do pedido inteiro e o texto que aparece
    private record Linha(long id, String texto, JsonNode json) {
        @Override
        public String toString() {
            return texto;
        }
    }

    private static final List<String> STATUS = List.of(
            "ABERTO", "EM_PREPARO", "PRONTO", "SAIU_PARA_ENTREGA", "ENTREGUE", "CANCELADO");

    private final ApiClient api;
    private final BorderPane raiz = new BorderPane();

    private final ComboBox<String> filtroStatus = new ComboBox<>();
    private final Button botaoAtualizar = new Button("Atualizar");
    private final ListView<Linha> lista = new ListView<>();

    private final Label cabecalho = new Label("Selecione um pedido");
    private final Label detalhes = new Label();
    private final ComboBox<String> comboNovoStatus = new ComboBox<>();
    private final Button botaoStatus = new Button("Mudar status");

    private final Label resumoPagamento = new Label();
    private final ComboBox<String> comboForma = new ComboBox<>();
    private final TextField campoValor = new TextField();
    private final TextField campoRecebido = new TextField();
    private final Button botaoPagar = new Button("Receber pagamento");
    private final Label mensagem = new Label();

    // id do pedido escolhido na lista (null = nenhum)
    private Long pedidoSelecionado;

    public PedidosView(ApiClient api) {
        this.api = api;
        montarTela();
        registrarEventos();
        habilitarPainel(false);
        carregar();
    }

    public Node getNode() {
        return raiz;
    }

    private void montarTela() {
        filtroStatus.getItems().add("TODOS");
        filtroStatus.getItems().addAll(STATUS);
        filtroStatus.getSelectionModel().selectFirst();

        comboNovoStatus.getItems().setAll(STATUS);
        comboNovoStatus.getSelectionModel().selectFirst();

        comboForma.getItems().setAll("DINHEIRO", "PIX", "CARTAO_CREDITO", "CARTAO_DEBITO");
        comboForma.getSelectionModel().selectFirst();
        campoValor.setPromptText("Valor a pagar");
        campoRecebido.setPromptText("Valor recebido (só dinheiro)");

        VBox esquerda = new VBox(8,
                titulo("Pedidos"),
                new HBox(8, filtroStatus, botaoAtualizar),
                lista);
        VBox.setVgrow(lista, Priority.ALWAYS);
        esquerda.setPrefWidth(440);

        cabecalho.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        detalhes.setWrapText(true);
        resumoPagamento.setWrapText(true);
        mensagem.setWrapText(true);

        VBox direita = new VBox(8,
                cabecalho,
                detalhes,
                new HBox(8, comboNovoStatus, botaoStatus),
                new Separator(),
                titulo("Pagamento"),
                resumoPagamento,
                comboForma, campoValor, campoRecebido,
                botaoPagar,
                mensagem);
        HBox.setHgrow(direita, Priority.ALWAYS);

        raiz.setPadding(new Insets(16));
        raiz.setCenter(new HBox(20, esquerda, direita));
    }

    private void registrarEventos() {
        botaoAtualizar.setOnAction(e -> carregar());
        filtroStatus.valueProperty().addListener((o, antes, depois) -> carregar());
        lista.getSelectionModel().selectedItemProperty()
                .addListener((o, antes, depois) -> selecionar(depois));
        comboForma.valueProperty().addListener((o, antes, depois) -> {
            campoRecebido.setDisable(!"DINHEIRO".equals(depois));
            campoRecebido.clear();
        });
        botaoStatus.setOnAction(e -> mudarStatus());
        botaoPagar.setOnAction(e -> pagar());
    }

    // ---------- lista ----------

    // Chamada também pela janela principal sempre que a aba é aberta
    public void carregar() {
        String filtro = filtroStatus.getValue();
        String caminho = (filtro == null || filtro.equals("TODOS"))
                ? "/pedidos" : "/pedidos?status=" + filtro;
        Long manter = pedidoSelecionado;

        Util.executar(() -> api.get(caminho), json -> {
            List<Linha> linhas = new ArrayList<>();
            for (JsonNode pedido : json) {
                linhas.add(montarLinha(pedido));
            }
            // setAll limpa a seleção, por isso o id foi guardado antes
            lista.getItems().setAll(linhas);
            if (manter != null) {
                for (Linha linha : linhas) {
                    if (linha.id() == manter) {
                        lista.getSelectionModel().select(linha);
                        break;
                    }
                }
            }
        }, this::erro);
    }

    private Linha montarLinha(JsonNode p) {
        long id = p.get("id").asLong();
        String criado = p.get("criadoEm").asText().replace('T', ' ');
        String hora = criado.length() >= 16 ? criado.substring(11, 16) : criado;
        String texto = "#" + id + "   " + p.get("tipo").asText() + "   " + p.get("status").asText()
                + "   " + dinheiro(p.get("total").decimalValue()) + "   (" + hora + ")";
        return new Linha(id, texto, p);
    }

    private void selecionar(Linha linha) {
        if (linha == null) {
            pedidoSelecionado = null;
            cabecalho.setText("Selecione um pedido");
            detalhes.setText("");
            resumoPagamento.setText("");
            habilitarPainel(false);
            return;
        }
        pedidoSelecionado = linha.id();
        JsonNode p = linha.json();
        cabecalho.setText("Pedido #" + linha.id() + " - " + p.get("tipo").asText()
                + " - " + p.get("status").asText());
        detalhes.setText(textoDosItens(p));
        habilitarPainel(true);
        carregarPagamentos(linha.id());
    }

    private String textoDosItens(JsonNode pedido) {
        StringBuilder texto = new StringBuilder();
        for (JsonNode item : pedido.get("itens")) {
            List<String> nomes = new ArrayList<>();
            for (JsonNode sabor : item.get("sabores")) {
                nomes.add(sabor.asText());
            }
            String separador = " / ";
            String prefixo = "";
            if (nomes.isEmpty()) {
                prefixo = "Montada: ";
                separador = ", ";
                for (JsonNode ingrediente : item.get("ingredientes")) {
                    nomes.add(ingrediente.asText());
                }
            }
            texto.append(item.get("quantidade").asInt()).append("x ")
                    .append(item.get("tamanho").asText()).append(" - ")
                    .append(prefixo).append(String.join(separador, nomes));
            String borda = item.get("borda").asText();
            if (!borda.equalsIgnoreCase("Sem borda")) {
                texto.append(" - borda ").append(borda);
            }
            texto.append("   ").append(dinheiro(item.get("subtotal").decimalValue())).append('\n');
        }
        return texto.toString();
    }

    // ---------- status ----------

    private void mudarStatus() {
        if (pedidoSelecionado == null) {
            return;
        }
        long id = pedidoSelecionado;
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("status", comboNovoStatus.getValue());

        Util.executar(() -> api.patch("/pedidos/" + id + "/status", corpo), resposta -> {
            info("Pedido #" + id + " agora está " + resposta.get("status").asText());
            carregar();
        }, this::erro);
    }

    // ---------- pagamento ----------

    private void carregarPagamentos(long id) {
        resumoPagamento.setText("Carregando pagamentos...");
        Util.executar(() -> api.get("/pedidos/" + id + "/pagamentos"),
                this::mostrarPagamentos, this::erro);
    }

    private void mostrarPagamentos(JsonNode resumo) {
        // Se o usuário já clicou em outro pedido, essa resposta é velha: ignora
        if (pedidoSelecionado == null || resumo.get("pedidoId").asLong() != pedidoSelecionado) {
            return;
        }
        BigDecimal saldo = resumo.get("saldo").decimalValue();

        StringBuilder texto = new StringBuilder();
        texto.append("Total ").append(dinheiro(resumo.get("total").decimalValue()))
                .append("    Pago ").append(dinheiro(resumo.get("pago").decimalValue()))
                .append("    Saldo ").append(dinheiro(saldo));
        if (resumo.get("quitado").asBoolean()) {
            texto.append("    (QUITADO)");
        }
        for (JsonNode pagamento : resumo.get("pagamentos")) {
            texto.append("\n   ").append(pagamento.get("forma").asText().replace('_', ' '))
                    .append("  ").append(dinheiro(pagamento.get("valor").decimalValue()));
            BigDecimal troco = pagamento.get("troco").decimalValue();
            if (troco.signum() > 0) {
                texto.append("  (troco ").append(dinheiro(troco)).append(")");
            }
        }
        resumoPagamento.setText(texto.toString());

        // Já deixa o saldo preenchido no campo de valor
        campoValor.setText(saldo.signum() > 0 ? saldo.toPlainString().replace('.', ',') : "");
    }

    private void pagar() {
        if (pedidoSelecionado == null) {
            return;
        }
        String forma = comboForma.getValue();
        BigDecimal valor;
        BigDecimal recebido = null;
        try {
            valor = Util.lerValor(campoValor.getText());
            if ("DINHEIRO".equals(forma) && !campoRecebido.getText().isBlank()) {
                recebido = Util.lerValor(campoRecebido.getText());
            }
        } catch (IllegalArgumentException e) {
            erro(e.getMessage());
            return;
        }

        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("forma", forma);
        corpo.put("valor", valor);
        if (recebido != null) {
            corpo.put("valorRecebido", recebido);
        }

        long id = pedidoSelecionado;
        Util.executar(() -> api.post("/pedidos/" + id + "/pagamentos", corpo), resumo -> {
            JsonNode pagamentos = resumo.get("pagamentos");
            BigDecimal troco = pagamentos.get(pagamentos.size() - 1).get("troco").decimalValue();
            campoRecebido.clear();
            info(troco.signum() > 0
                    ? "Pagamento recebido. TROCO: " + dinheiro(troco)
                    : "Pagamento recebido.");
            mostrarPagamentos(resumo);
        }, this::erro);
    }

    // ---------- utilidades ----------

    private void habilitarPainel(boolean ligado) {
        comboNovoStatus.setDisable(!ligado);
        botaoStatus.setDisable(!ligado);
        comboForma.setDisable(!ligado);
        campoValor.setDisable(!ligado);
        campoRecebido.setDisable(!ligado || !"DINHEIRO".equals(comboForma.getValue()));
        botaoPagar.setDisable(!ligado);
    }

    private void info(String texto) {
        mensagem.setText(texto);
        mensagem.setStyle("-fx-text-fill: #1b5e20; -fx-font-weight: bold;");
    }

    private void erro(String texto) {
        mensagem.setText(texto);
        mensagem.setStyle("-fx-text-fill: #b00020; -fx-font-weight: bold;");
    }

    private static Label titulo(String texto) {
        Label label = new Label(texto);
        label.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        return label;
    }
}

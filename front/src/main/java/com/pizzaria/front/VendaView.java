package com.pizzaria.front;

import com.fasterxml.jackson.databind.JsonNode;
import com.pizzaria.front.api.ApiClient;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.Spinner;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class VendaView {

    // Item de lista/combo: guarda o id (pra API) e o texto (pra tela)
    private record Opcao(Long id, String nome, String texto) {
        @Override
        public String toString() {
            return texto;
        }
    }

    private record Catalogo(List<Opcao> tamanhos, List<Opcao> bordas,
                            List<Opcao> sabores, List<Opcao> ingredientes) {
    }

    private record ItemCarrinho(String modo, Long tamanhoId, Long bordaId, List<Long> ids,
                                int quantidade, BigDecimal precoUnitario, String descricao) {
        BigDecimal subtotal() {
            return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
        }

        @Override
        public String toString() {
            return quantidade + "x " + descricao + "  -  " + dinheiro(subtotal());
        }
    }

    private final ApiClient api;
    private final BorderPane raiz = new BorderPane();

    private final ComboBox<Opcao> comboTamanho = new ComboBox<>();
    private final ComboBox<Opcao> comboBorda = new ComboBox<>();
    private final RadioButton radioPronta = new RadioButton("Sabores do cardápio");
    private final RadioButton radioMontada = new RadioButton("Montar com ingredientes");
    private final ListView<Opcao> listaOpcoes = new ListView<>();
    private final Spinner<Integer> quantidade = new Spinner<>(1, 20, 1);
    private final Label precoLabel = new Label();
    private final Button botaoAdicionar = new Button("Adicionar ao carrinho");

    private final ListView<ItemCarrinho> carrinho = new ListView<>();
    private final Label totalLabel = new Label();
    private final ComboBox<String> comboTipo = new ComboBox<>();
    private final Button botaoRemover = new Button("Remover item");
    private final Button botaoFinalizar = new Button("Finalizar pedido");
    private final Label mensagem = new Label();

    private final List<Opcao> sabores = new ArrayList<>();
    private final List<Opcao> ingredientes = new ArrayList<>();

    // null = ainda não tem um preço válido para o que está selecionado
    private BigDecimal precoAtual;
    // Se o usuário muda a escolha rápido, respostas antigas da API são ignoradas
    private int versaoCalculo = 0;

    public VendaView(ApiClient api) {
        this.api = api;
        montarTela();
        registrarEventos();
        radioPronta.setSelected(true);
        atualizarTotal();
        carregarCatalogo();
    }

    public Node getNode() {
        return raiz;
    }

    private void montarTela() {
        ToggleGroup grupo = new ToggleGroup();
        radioPronta.setToggleGroup(grupo);
        radioMontada.setToggleGroup(grupo);

        comboTamanho.setMaxWidth(Double.MAX_VALUE);
        comboBorda.setMaxWidth(Double.MAX_VALUE);
        listaOpcoes.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        botaoAdicionar.setDisable(true);
        precoLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        VBox form = new VBox(8,
                titulo("Montar pizza"),
                new Label("Tamanho"), comboTamanho,
                new Label("Borda"), comboBorda,
                new HBox(16, radioPronta, radioMontada),
                new Label("Segure Ctrl e clique para marcar mais de um (meio a meio)"),
                listaOpcoes,
                new HBox(8, new Label("Quantidade"), quantidade),
                precoLabel,
                botaoAdicionar);
        VBox.setVgrow(listaOpcoes, Priority.ALWAYS);
        form.setPrefWidth(440);

        comboTipo.getItems().setAll("BALCAO", "MESA", "DELIVERY");
        comboTipo.getSelectionModel().selectFirst();
        botaoRemover.setDisable(true);
        botaoFinalizar.setDisable(true);
        totalLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        mensagem.setWrapText(true);

        VBox lado = new VBox(8,
                titulo("Carrinho"),
                carrinho,
                botaoRemover,
                totalLabel,
                new HBox(8, new Label("Tipo do pedido"), comboTipo),
                botaoFinalizar,
                mensagem);
        VBox.setVgrow(carrinho, Priority.ALWAYS);

        HBox centro = new HBox(20, form, lado);
        HBox.setHgrow(lado, Priority.ALWAYS);
        raiz.setPadding(new Insets(16));
        raiz.setCenter(centro);
    }

    private void registrarEventos() {
        comboTamanho.valueProperty().addListener((o, antes, depois) -> recalcular());
        comboBorda.valueProperty().addListener((o, antes, depois) -> recalcular());
        radioPronta.getToggleGroup().selectedToggleProperty()
                .addListener((o, antes, depois) -> trocarModo());
        listaOpcoes.getSelectionModel().getSelectedItems()
                .addListener((ListChangeListener<Opcao>) mudanca -> recalcular());
        carrinho.getSelectionModel().selectedItemProperty()
                .addListener((o, antes, depois) -> botaoRemover.setDisable(depois == null));

        botaoAdicionar.setOnAction(e -> adicionar());
        botaoRemover.setOnAction(e -> remover());
        botaoFinalizar.setOnAction(e -> finalizar());
    }

    private void trocarModo() {
        listaOpcoes.getItems().setAll(radioPronta.isSelected() ? sabores : ingredientes);
        listaOpcoes.getSelectionModel().clearSelection();
        recalcular();
    }

    // ---------- catálogo ----------

    private void carregarCatalogo() {
        mensagem.setText("Carregando catálogo...");
        CompletableFuture
                .supplyAsync(this::buscarCatalogo)
                .thenAccept(c -> Platform.runLater(() -> mostrarCatalogo(c)))
                .exceptionally(erro -> {
                    Platform.runLater(() ->
                            mensagem.setText("Erro ao carregar o catálogo: " + textoDoErro(erro)));
                    return null;
                });
    }

    private Catalogo buscarCatalogo() {
        List<Opcao> tamanhos = new ArrayList<>();
        for (JsonNode t : api.get("/tamanhos")) {
            String nome = t.get("nome").asText();
            tamanhos.add(new Opcao(t.get("id").asLong(), nome, nome + " ("
                    + t.get("fatias").asInt() + " fatias, até "
                    + t.get("maxSabores").asInt() + " sabores)"));
        }

        List<Opcao> bordas = new ArrayList<>();
        for (JsonNode b : api.get("/bordas")) {
            String nome = b.get("nome").asText();
            BigDecimal preco = b.get("precoAdicional").decimalValue();
            String texto = preco.signum() > 0 ? nome + " (+ " + dinheiro(preco) + ")" : nome;
            bordas.add(new Opcao(b.get("id").asLong(), nome, texto));
        }

        List<Opcao> listaSabores = new ArrayList<>();
        for (JsonNode s : api.get("/sabores")) {
            String nome = s.get("nome").asText();
            listaSabores.add(new Opcao(s.get("id").asLong(), nome,
                    nome + "  [" + s.get("categoria").asText() + "]"));
        }

        List<Opcao> listaIngredientes = new ArrayList<>();
        for (JsonNode i : api.get("/ingredientes")) {
            String nome = i.get("nome").asText();
            BigDecimal extra = i.get("precoExtra").decimalValue();
            listaIngredientes.add(new Opcao(i.get("id").asLong(), nome,
                    nome + "  (+ " + dinheiro(extra) + ")"));
        }
        return new Catalogo(tamanhos, bordas, listaSabores, listaIngredientes);
    }

    private void mostrarCatalogo(Catalogo c) {
        sabores.clear();
        sabores.addAll(c.sabores());
        ingredientes.clear();
        ingredientes.addAll(c.ingredientes());

        comboTamanho.getItems().setAll(c.tamanhos());
        comboBorda.getItems().setAll(c.bordas());
        comboTamanho.getSelectionModel().selectFirst();
        comboBorda.getSelectionModel().selectFirst();
        trocarModo();
        mensagem.setText("");
    }

    // ---------- preço ----------

    private void recalcular() {
        precoAtual = null;
        botaoAdicionar.setDisable(true);

        Opcao tamanho = comboTamanho.getValue();
        Opcao borda = comboBorda.getValue();
        List<Long> ids = idsSelecionados();
        boolean pronta = radioPronta.isSelected();

        if (tamanho == null || ids.isEmpty()) {
            mostrarPreco("Escolha o tamanho e " + (pronta ? "os sabores" : "os ingredientes"), false);
            return;
        }

        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("tamanhoId", tamanho.id());
        corpo.put("bordaId", borda == null ? null : borda.id());
        corpo.put(pronta ? "saborIds" : "ingredienteIds", ids);
        String caminho = pronta ? "/pizzas/calcular" : "/pizzas/calcular-montagem";

        int versao = ++versaoCalculo;
        mostrarPreco("Calculando...", false);
        CompletableFuture
                .supplyAsync(() -> api.post(caminho, corpo).get("total").decimalValue())
                .thenAccept(total -> Platform.runLater(() -> {
                    if (versao != versaoCalculo) {
                        return;
                    }
                    precoAtual = total;
                    botaoAdicionar.setDisable(false);
                    mostrarPreco("Preço unitário: " + dinheiro(total), false);
                }))
                .exceptionally(erro -> {
                    Platform.runLater(() -> {
                        if (versao == versaoCalculo) {
                            mostrarPreco(textoDoErro(erro), true);
                        }
                    });
                    return null;
                });
    }

    private List<Long> idsSelecionados() {
        List<Long> ids = new ArrayList<>();
        for (Opcao o : listaOpcoes.getSelectionModel().getSelectedItems()) {
            ids.add(o.id());
        }
        return ids;
    }

    private void mostrarPreco(String texto, boolean erro) {
        precoLabel.setText(texto);
        precoLabel.setStyle(erro
                ? "-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #b00020;"
                : "-fx-font-size: 15px; -fx-font-weight: bold;");
    }

    // ---------- carrinho ----------

    private void adicionar() {
        if (precoAtual == null) {
            return;
        }
        boolean pronta = radioPronta.isSelected();
        Opcao tamanho = comboTamanho.getValue();
        Opcao borda = comboBorda.getValue();

        List<String> nomes = new ArrayList<>();
        for (Opcao o : listaOpcoes.getSelectionModel().getSelectedItems()) {
            nomes.add(o.nome());
        }

        String descricao = tamanho.nome() + " - "
                + (pronta ? String.join(" / ", nomes) : "Montada: " + String.join(", ", nomes));
        if (borda != null && !borda.nome().equalsIgnoreCase("Sem borda")) {
            descricao += " - borda " + borda.nome();
        }

        carrinho.getItems().add(new ItemCarrinho(
                pronta ? "PRONTA" : "MONTADA",
                tamanho.id(),
                borda == null ? null : borda.id(),
                idsSelecionados(),
                quantidade.getValue(),
                precoAtual,
                descricao));

        listaOpcoes.getSelectionModel().clearSelection();
        quantidade.getValueFactory().setValue(1);
        mensagem.setText("");
        atualizarTotal();
    }

    private void remover() {
        int indice = carrinho.getSelectionModel().getSelectedIndex();
        if (indice >= 0) {
            carrinho.getItems().remove(indice);
            atualizarTotal();
        }
    }

    private void atualizarTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemCarrinho item : carrinho.getItems()) {
            total = total.add(item.subtotal());
        }
        totalLabel.setText("Total: " + dinheiro(total));
        botaoFinalizar.setDisable(carrinho.getItems().isEmpty());
    }

    // ---------- pedido ----------

    private void finalizar() {
        List<Map<String, Object>> itens = new ArrayList<>();
        for (ItemCarrinho i : carrinho.getItems()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("modo", i.modo());
            item.put("tamanhoId", i.tamanhoId());
            item.put("bordaId", i.bordaId());
            item.put("PRONTA".equals(i.modo()) ? "saborIds" : "ingredienteIds", i.ids());
            item.put("quantidade", i.quantidade());
            itens.add(item);
        }

        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("tipo", comboTipo.getValue());
        corpo.put("itens", itens);

        if ("DELIVERY".equals(comboTipo.getValue())) {
            java.util.Optional<Map<String, Object>> entrega = EntregaDialog.pedir();
            if (entrega.isEmpty()) {
                return;
            }
            corpo.putAll(entrega.get());
        }

        botaoFinalizar.setDisable(true);
        mensagem.setText("Enviando pedido...");
        CompletableFuture
                .supplyAsync(() -> api.post("/pedidos", corpo))
                .thenAccept(resposta -> Platform.runLater(() -> pedidoCriado(resposta)))
                .exceptionally(erro -> {
                    Platform.runLater(() -> {
                        mensagem.setText("Erro: " + textoDoErro(erro));
                        botaoFinalizar.setDisable(false);
                    });
                    return null;
                });
    }

    private void pedidoCriado(JsonNode pedido) {
        long id = pedido.get("id").asLong();
        BigDecimal total = pedido.get("total").decimalValue();
        carrinho.getItems().clear();
        atualizarTotal();
        mensagem.setText("Pedido #" + id + " criado - " + dinheiro(total));
    }

    // ---------- utilidades ----------

    private static Label titulo(String texto) {
        Label label = new Label(texto);
        label.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        return label;
    }

    private static String dinheiro(BigDecimal valor) {
        return String.format(Locale.of("pt", "BR"), "R$ %,.2f", valor);
    }

    private static String textoDoErro(Throwable erro) {
        Throwable causa = (erro instanceof CompletionException && erro.getCause() != null)
                ? erro.getCause() : erro;
        return causa.getMessage();
    }
}

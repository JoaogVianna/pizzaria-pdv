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
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import java.text.Normalizer;
import java.util.LinkedHashSet;
import java.util.Set;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

public class VendaView {

    // Guarda o id usado pela API e o texto mostrado na tela.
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
    private final FlowPane gradeOpcoes = new FlowPane(12, 12);
    private final ScrollPane rolagemOpcoes = new ScrollPane(gradeOpcoes);
    private final TextField busca = new TextField();
    private final Set<Long> selecionados = new LinkedHashSet<>();
    private final Spinner<Integer> quantidade = new Spinner<>(1, 20, 1);
    private final Label precoLabel = new Label();
    private final Button botaoAdicionar = new Button("Adicionar ao carrinho");

    private final VBox carrinho = new VBox(10);
    private final ScrollPane rolagemCarrinho = new ScrollPane(carrinho);
    private final List<ItemCarrinho> itensCarrinho = new ArrayList<>();
    private final Label contadorCarrinho = new Label("0 itens");
    private final Label totalLabel = new Label();
    private final ComboBox<String> comboTipo = new ComboBox<>();
    private final Button botaoFinalizar = new Button("Finalizar pedido");
    private final Label mensagem = new Label();

    private final List<Opcao> sabores = new ArrayList<>();
    private final List<Opcao> ingredientes = new ArrayList<>();
    private final Map<Long, List<String>> ingredientesPorSabor = new LinkedHashMap<>();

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
        gradeOpcoes.setPrefWrapLength(560);
        gradeOpcoes.getStyleClass().add("grade-cards");
        rolagemOpcoes.setFitToWidth(true);
        rolagemOpcoes.getStyleClass().add("rolagem-transparente");
        rolagemCarrinho.setFitToWidth(true);
        rolagemCarrinho.getStyleClass().add("rolagem-transparente");
        busca.setPromptText("Buscar sabor ou ingrediente");
        botaoAdicionar.setDisable(true);
        botaoAdicionar.getStyleClass().add("adicionar");
        precoLabel.getStyleClass().add("preco-venda");

        Label rotuloTamanho = new Label("Tamanho");
        Label rotuloBorda = new Label("Borda");
        Label rotuloQuantidade = new Label("Quantidade");
        rotuloTamanho.getStyleClass().add("rotulo");
        rotuloBorda.getStyleClass().add("rotulo");
        rotuloQuantidade.getStyleClass().add("rotulo");
        radioPronta.getStyleClass().add("radio-opcao");
        radioMontada.getStyleClass().add("radio-opcao");
        VBox form = new VBox(12,
                titulo("Montar pizza"),
                rotuloTamanho, comboTamanho,
                rotuloBorda, comboBorda,
                new HBox(16, radioPronta, radioMontada), busca, rolagemOpcoes,
                new HBox(8, rotuloQuantidade, quantidade), precoLabel, botaoAdicionar);
        form.getStyleClass().add("painel-venda");
        VBox.setVgrow(rolagemOpcoes, Priority.ALWAYS);
        form.setPrefWidth(600);

        comboTipo.getItems().setAll("BALCAO", "MESA", "DELIVERY");
        comboTipo.getSelectionModel().selectFirst();
        botaoFinalizar.setDisable(true);
        botaoFinalizar.getStyleClass().add("finalizar");
        totalLabel.getStyleClass().add("total-venda");
        mensagem.setWrapText(true);
        Label cabecalhoCarrinho = titulo("Carrinho");
        HBox faixaCarrinho = new HBox(12, cabecalhoCarrinho, contadorCarrinho);
        faixaCarrinho.getStyleClass().add("cabecalho-carrinho");
        cabecalhoCarrinho.getStyleClass().add("titulo-carrinho");
        contadorCarrinho.getStyleClass().add("contador-carrinho");
        carrinho.getStyleClass().add("lista-carrinho");
        Label rotuloTipo = new Label("Tipo do pedido");
        rotuloTipo.getStyleClass().add("rotulo");
        VBox lado = new VBox(16, faixaCarrinho, rolagemCarrinho, totalLabel,
                new HBox(8, rotuloTipo, comboTipo), botaoFinalizar, mensagem);
        lado.getStyleClass().add("painel-carrinho");
        VBox.setVgrow(rolagemCarrinho, Priority.ALWAYS);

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
        busca.textProperty().addListener((o, antes, depois) -> mostrarOpcoes());
        botaoAdicionar.setOnAction(e -> adicionar());
        botaoFinalizar.setOnAction(e -> finalizar());
    }

    private void trocarModo() {
        selecionados.clear();
        mostrarOpcoes();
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
            Opcao opcao = new Opcao(s.get("id").asLong(), nome, s.get("categoria").asText());
            listaSabores.add(opcao);
            List<String> nomesIngredientes = new ArrayList<>();
            s.path("ingredientes").forEach(i -> nomesIngredientes.add(i.asText()));
            ingredientesPorSabor.put(opcao.id(), nomesIngredientes);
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

    private void mostrarOpcoes() {
        gradeOpcoes.getChildren().clear();
        List<Opcao> opcoes = radioPronta.isSelected() ? sabores : ingredientes;
        String filtro = normalizar(busca.getText());
        for (Opcao opcao : opcoes) {
            List<String> detalhes;
            String categoria;
            if (radioPronta.isSelected()) {
                detalhes = ingredientesPorSabor.getOrDefault(opcao.id(), List.of());
                categoria = opcao.texto();
            } else {
                detalhes = List.of();
                categoria = opcao.texto();
            }
            String textoBusca = normalizar(opcao.nome() + " " + categoria + " " + String.join(" ", detalhes));
            if (!textoBusca.contains(filtro)) continue;
            VBox cartao = new VBox(5);
            cartao.setPrefWidth(245);
            cartao.setMinHeight(104);
            cartao.setPadding(new Insets(12));
            cartao.getStyleClass().add("cartao-sabor");
            boolean selecionado = selecionados.contains(opcao.id());
            if (selecionado) cartao.getStyleClass().add("selecionado");
            Label nome = new Label(opcao.nome());
            nome.getStyleClass().add("nome-sabor");
            Label tag = new Label(categoria);
            tag.getStyleClass().add("tag-categoria");
            Label ingredientesLabel = new Label(radioPronta.isSelected()
                    ? String.join(", ", detalhes) : "Ingrediente extra");
            ingredientesLabel.setWrapText(true);
            Circle bolinha = new Circle(16);
            bolinha.getStyleClass().add("miniatura-fundo");
            bolinha.getStyleClass().add("miniatura-cor-" + Math.floorMod(opcao.nome().hashCode(), 4));
            Label inicial = new Label(opcao.nome().substring(0, 1).toUpperCase(Locale.ROOT));
            StackPane icone = new StackPane(bolinha, inicial);
            icone.getStyleClass().add("miniatura-sabor");
            inicial.getStyleClass().add("miniatura-inicial");
            Label check = new Label("✓");
            check.getStyleClass().add("check-sabor");
            check.setVisible(selecionado);
            check.setManaged(selecionado);
            HBox linha = new HBox(9, icone, nome, check);
            linha.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            cartao.getChildren().addAll(linha, tag, ingredientesLabel);
            cartao.setOnMouseClicked(e -> {
                if (!selecionados.add(opcao.id())) selecionados.remove(opcao.id());
                mostrarOpcoes();
                recalcular();
            });
            gradeOpcoes.getChildren().add(cartao);
        }
    }

    private void adicionarCardCarrinho(ItemCarrinho item) {
        Label miniatura = new Label("P");
        miniatura.getStyleClass().add("miniatura-carrinho");
        Label descricao = new Label(item.quantidade() + "×  " + item.descricao());
        descricao.setWrapText(true);
        descricao.getStyleClass().add("descricao-carrinho");
        Label preco = new Label(dinheiro(item.subtotal()));
        preco.getStyleClass().add("preco-carrinho");
        Button remover = new Button("✕");
        remover.getStyleClass().add("remover-carrinho");
        remover.setOnAction(e -> {
            itensCarrinho.remove(item);
            carrinho.getChildren().remove(remover.getParent());
            atualizarTotal();
        });
        HBox card = new HBox(12, miniatura, descricao, preco, remover);
        card.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        HBox.setHgrow(descricao, Priority.ALWAYS);
        card.setPadding(new Insets(12));
        card.getStyleClass().add("card-item-carrinho");
        carrinho.getChildren().add(card);
    }

    private static String normalizar(String texto) {
        return Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    // ---------- preço ----------

    private void recalcular() {
        int versao = ++versaoCalculo;
        precoAtual = null;
        botaoAdicionar.setDisable(true);

        Opcao tamanho = comboTamanho.getValue();
        Opcao borda = comboBorda.getValue();
        List<Long> ids = new ArrayList<>(selecionados);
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
        ids.addAll(selecionados);
        return ids;
    }

    private void mostrarPreco(String texto, boolean erro) {
        precoLabel.setText(texto);
        precoLabel.getStyleClass().removeAll("mensagem-erro");
        if (erro) precoLabel.getStyleClass().add("mensagem-erro");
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
        List<Opcao> opcoes = radioPronta.isSelected() ? sabores : ingredientes;
        for (Opcao o : opcoes) {
            if (selecionados.contains(o.id())) nomes.add(o.nome());
        }

        String descricao = tamanho.nome() + " - "
                + (pronta ? String.join(" / ", nomes) : "Montada: " + String.join(", ", nomes));
        if (borda != null && !borda.nome().equalsIgnoreCase("Sem borda")) {
            descricao += " - borda " + borda.nome();
        }

        ItemCarrinho item = new ItemCarrinho(
                pronta ? "PRONTA" : "MONTADA", tamanho.id(), borda == null ? null : borda.id(),
                idsSelecionados(), quantidade.getValue(), precoAtual, descricao);
        itensCarrinho.add(item);
        adicionarCardCarrinho(item);
        selecionados.clear();
        mostrarOpcoes();
        quantidade.getValueFactory().setValue(1);
        mensagem.setText("");
        atualizarTotal();
    }

    private void atualizarTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemCarrinho item : itensCarrinho) total = total.add(item.subtotal());
        totalLabel.setText("Total: " + dinheiro(total));
        contadorCarrinho.setText(itensCarrinho.size() + (itensCarrinho.size() == 1 ? " item" : " itens"));
        botaoFinalizar.setDisable(itensCarrinho.isEmpty());
    }

    // ---------- pedido ----------

    private void finalizar() {
        List<Map<String, Object>> itens = new ArrayList<>();
        for (ItemCarrinho i : itensCarrinho) {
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
        itensCarrinho.clear();
        carrinho.getChildren().clear();
        atualizarTotal();
        mensagem.setText("Pedido #" + id + " criado - " + dinheiro(total));
    }

    // ---------- utilidades ----------

    private static Label titulo(String texto) {
        Label label = new Label(texto);
        label.getStyleClass().add("titulo-secao");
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

package com.pizzaria.front;

import static com.pizzaria.front.Util.dinheiro;

import com.fasterxml.jackson.databind.JsonNode;
import com.pizzaria.front.api.ApiClient;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.application.HostServices;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ListCell;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class PedidosView {
    private final Button botaoPix = new Button("Gerar Pix (QR code)");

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
    private final HostServices hostServices;
    private final BorderPane raiz = new BorderPane();
    // telefone digitado por pedido, só pra não digitar de novo
    private final Map<Long, String> telefones = new HashMap<>();

    private final ComboBox<String> filtroStatus = new ComboBox<>();
    private final Button botaoAtualizar = new Button("Atualizar");
    private final ListView<Linha> lista = new ListView<>();

    private final Label cabecalho = new Label("Selecione um pedido");
    private final Label detalhes = new Label();
    private final ComboBox<String> comboNovoStatus = new ComboBox<>();
    private final Button botaoStatus = new Button("Mudar status");
    private final Button botaoWhats = new Button("Avisar no WhatsApp");

    private final Label resumoPagamento = new Label();
    private final ComboBox<String> comboForma = new ComboBox<>();
    private final TextField campoValor = new TextField();
    private final TextField campoRecebido = new TextField();
    private final Button botaoPagar = new Button("Receber pagamento");
    private final Label mensagem = new Label();

    // id do pedido escolhido na lista (null = nenhum)
    private Long pedidoSelecionado;

    public PedidosView(ApiClient api, HostServices hostServices) {
        this.api = api;
        this.hostServices = hostServices;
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

        lista.setCellFactory(visualizacao -> new ListCell<>() {
            @Override
            protected void updateItem(Linha linha, boolean vazio) {
                super.updateItem(linha, vazio);
                if (vazio || linha == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                JsonNode pedido = linha.json();
                String status = pedido.path("status").asText();
                String tipo = pedido.path("tipo").asText();
                String criado = pedido.path("criadoEm").asText().replace('T', ' ');
                String hora = criado.length() >= 16 ? criado.substring(11, 16) : criado;
                Label id = new Label("Pedido #" + linha.id());
                id.getStyleClass().add("pedido-id");
                Label total = new Label(dinheiro(pedido.path("total").decimalValue()));
                total.getStyleClass().add("pedido-total");
                Region espaco = new Region();
                HBox.setHgrow(espaco, Priority.ALWAYS);
                HBox topo = new HBox(8, id, espaco, total);

                Label chipTipo = new Label(tipo);
                chipTipo.getStyleClass().addAll("chip", "chip-tipo");
                Label chipStatus = new Label(status.replace('_', ' '));
                chipStatus.getStyleClass().addAll("chip", classeStatus(status));
                Label horario = new Label(hora);
                horario.getStyleClass().add("pedido-hora");
                HBox rodape = new HBox(6, chipTipo, chipStatus, horario);
                VBox conteudo = new VBox(7, topo, rodape);
                conteudo.getStyleClass().add("pedido-cell");
                setText(null);
                setGraphic(conteudo);
            }
        });

        VBox esquerda = new VBox(8,
                titulo("Pedidos"),
                new HBox(8, filtroStatus, botaoAtualizar),
                lista);
        esquerda.getStyleClass().add("painel-pedidos");
        VBox.setVgrow(lista, Priority.ALWAYS);
        esquerda.setPrefWidth(440);

        cabecalho.getStyleClass().add("titulo-secao");
        detalhes.setWrapText(true);
        detalhes.getStyleClass().add("detalhes-pedido");
        resumoPagamento.setWrapText(true);
        resumoPagamento.getStyleClass().add("resumo-pagamento");
        mensagem.setWrapText(true);

        VBox detalhesCard = new VBox(12, cabecalho, detalhes);
        detalhesCard.getStyleClass().add("card-painel");
        HBox acoesStatus = new HBox(8, comboNovoStatus, botaoStatus, botaoWhats, botaoPix);
        acoesStatus.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        botaoPix.getStyleClass().add("botao-pix");
        VBox pagamentoCard = new VBox(12,
                titulo("Pagamento"), resumoPagamento,
                new HBox(10, comboForma, campoValor), campoRecebido, botaoPagar);
        pagamentoCard.getStyleClass().add("card-pagamento");
        VBox direita = new VBox(16, detalhesCard, acoesStatus, pagamentoCard, mensagem);
        direita.getStyleClass().add("painel-pedidos-direita");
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
        botaoWhats.getStyleClass().add("whats");
        botaoWhats.setOnAction(e -> avisarWhatsApp());
        botaoPix.setOnAction(e -> {
            try {
                PixDialog.mostrar(Util.lerValor(campoValor.getText()));
            } catch (IllegalArgumentException ex) {
                new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING, ex.getMessage()).showAndWait();
            }
        });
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
        if (pedido.hasNonNull("clienteNome")) {
            texto.append("Cliente: ").append(pedido.get("clienteNome").asText());
            if (pedido.hasNonNull("clienteTelefone")) {
                texto.append(" - ").append(pedido.get("clienteTelefone").asText());
            }
            texto.append('\n');
        }
        JsonNode end = pedido.get("endereco");
        if (end != null && !end.isNull()) {
            texto.append("Entrega: ").append(end.path("logradouro").asText())
                    .append(", ").append(end.path("numero").asText());
            if (end.hasNonNull("complemento")) {
                texto.append(" (").append(end.get("complemento").asText()).append(")");
            }
            texto.append(" - ").append(end.path("bairro").asText()).append(", ")
                    .append(end.path("cidade").asText()).append("/").append(end.path("uf").asText());
            if (end.hasNonNull("cep")) {
                texto.append(" - CEP ").append(end.get("cep").asText());
            }
            texto.append("\n\n");
        }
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

    // ---------- WhatsApp ----------

    private void avisarWhatsApp() {
        Linha escolhida = lista.getSelectionModel().getSelectedItem();
        if (escolhida != null && escolhida.json().hasNonNull("clienteTelefone")) {
            String numero = "55" + escolhida.json().get("clienteTelefone").asText();
            String texto = java.net.URLEncoder.encode(mensagemDoPedido(escolhida.json()),
                    java.nio.charset.StandardCharsets.UTF_8).replace("+", "%20");
            hostServices.showDocument("https://wa.me/" + numero + "?text=" + texto);
            return;
        }
        Linha linha = lista.getSelectionModel().getSelectedItem();
        if (linha == null) {
            return;
        }
        TextInputDialog dialogo = new TextInputDialog(telefones.getOrDefault(linha.id(), ""));
        dialogo.setTitle("Avisar no WhatsApp");
        dialogo.setHeaderText("Pedido #" + linha.id());
        dialogo.setContentText("Telefone do cliente (com DDD):");
        dialogo.showAndWait().ifPresent(texto -> {
            String numero = normalizarTelefone(texto);
            if (numero == null) {
                erro("Telefone inválido: digite o DDD e o número, ex.: 11 91234-5678");
                return;
            }
            telefones.put(linha.id(), texto);
            String mensagemPronta = URLEncoder.encode(mensagemDoPedido(linha.json()), StandardCharsets.UTF_8)
                    .replace("+", "%20");
            hostServices.showDocument("https://wa.me/" + numero + "?text=" + mensagemPronta);
            info("Abrindo o WhatsApp...");
        });
    }

    // Aceita "11 91234-5678" e devolve "5511912345678" (ou null se não parecer um telefone)
    private static String normalizarTelefone(String texto) {
        String digitos = texto == null ? "" : texto.replaceAll("\\D", "");
        if (digitos.length() == 10 || digitos.length() == 11) {
            digitos = "55" + digitos;
        }
        boolean tamanhoCerto = digitos.length() == 12 || digitos.length() == 13;
        return tamanhoCerto && digitos.startsWith("55") ? digitos : null;
    }

    private static String mensagemDoPedido(JsonNode pedido) {
        long id = pedido.get("id").asLong();
        String tipo = pedido.get("tipo").asText();
        String total = dinheiro(pedido.get("total").decimalValue());
        return switch (pedido.get("status").asText()) {
            case "ABERTO" -> "Olá! Recebemos o seu pedido #" + id + ". Total: " + total + ".";
            case "EM_PREPARO" -> "Seu pedido #" + id + " já está sendo preparado!";
            case "PRONTO" -> tipo.equals("DELIVERY")
                    ? "Seu pedido #" + id + " está pronto e já já sai para entrega!"
                    : "Seu pedido #" + id + " está pronto para retirada!";
            case "SAIU_PARA_ENTREGA" -> "Seu pedido #" + id + " saiu para entrega. Já está a caminho!";
            case "ENTREGUE" -> "Pedido #" + id + " entregue. Obrigado pela preferência!";
            case "CANCELADO" -> "Seu pedido #" + id + " foi cancelado. Qualquer dúvida, é só responder esta mensagem.";
            default -> "Informações sobre o seu pedido #" + id + ".";
        };
    }

    // ---------- utilidades ----------

    private void habilitarPainel(boolean ligado) {
        comboNovoStatus.setDisable(!ligado);
        botaoStatus.setDisable(!ligado);
        botaoWhats.setDisable(!ligado);
        botaoPix.setDisable(!ligado);
        comboForma.setDisable(!ligado);
        campoValor.setDisable(!ligado);
        campoRecebido.setDisable(!ligado || !"DINHEIRO".equals(comboForma.getValue()));
        botaoPagar.setDisable(!ligado);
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

    private static String classeStatus(String status) {
        return switch (status) {
            case "ABERTO" -> "status-aberto";
            case "EM_PREPARO" -> "status-em-preparo";
            case "PRONTO" -> "status-pronto";
            case "SAIU_PARA_ENTREGA" -> "status-saiu-para-entrega";
            case "ENTREGUE" -> "status-entregue";
            case "CANCELADO" -> "status-cancelado";
            default -> "chip-tipo";
        };
    }

    private static Label titulo(String texto) {
        Label label = new Label(texto);
        label.getStyleClass().add("titulo-secao");
        return label;
    }
}

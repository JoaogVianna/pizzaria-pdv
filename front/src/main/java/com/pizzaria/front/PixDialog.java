package com.pizzaria.front;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.Map;

public final class PixDialog {

    private PixDialog() {}

    public static void mostrar(BigDecimal valor) {
        Stage janela = new Stage();
        janela.setTitle("Pagamento via Pix");
        janela.initModality(Modality.APPLICATION_MODAL);

        String chave = System.getenv("PIX_CHAVE");
        VBox caixa;
        if (chave == null || chave.isBlank()) {
            Label aviso = new Label("A chave Pix não está configurada. Defina PIX_CHAVE e reinicie o PDV. Adicione a linha PIX_CHAVE=sua-chave ao arquivo .env local (copie .env.example para começar).");
            aviso.setWrapText(true);
            aviso.setStyle("-fx-font-size: 16px; -fx-text-fill: #b00020;");
            caixa = new VBox(16, new Label("Pix indisponível"), aviso);
        } else {
            String nome = valorEnv("PIX_NOME", "Pizzaria PDV");
            String cidade = valorEnv("PIX_CIDADE", "Sao Paulo");
            String codigo = PixBrCode.gerar(chave, nome, cidade, valor);
            ImageView qr = new ImageView(criarQr(codigo, 270));
            qr.setFitWidth(270);
            qr.setFitHeight(270);
            qr.setPreserveRatio(true);

            TextArea texto = new TextArea(codigo);
            texto.setEditable(false);
            texto.setWrapText(true);
            texto.setPrefRowCount(4);
            texto.setPrefHeight(100);
            texto.setMaxWidth(Double.MAX_VALUE);

            Button copiar = new Button("Copiar código");
            copiar.setOnAction(e -> {
                ClipboardContent conteudo = new ClipboardContent();
                conteudo.putString(codigo);
                Clipboard.getSystemClipboard().setContent(conteudo);
                copiar.setText("Copiado ✓");
            });

            Label titulo = new Label("Pix: " + Util.dinheiro(valor));
            titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
            Label aviso = new Label("Confira o recebimento no app do banco e depois clique em \"Receber pagamento\".");
            aviso.setWrapText(true);
            caixa = new VBox(10, titulo, qr, texto, copiar, aviso);
        }

        caixa.setAlignment(Pos.CENTER);
        caixa.setPadding(new Insets(20));
        caixa.setPrefSize(420, 680);
        Scene cena = new Scene(caixa, 420, 680);
        cena.getStylesheets().add(PixDialog.class.getResource("/estilo.css").toExternalForm());
        janela.setScene(cena);
        janela.setMinWidth(420);
        janela.setMinHeight(680);
        janela.setWidth(420);
        janela.setHeight(680);
        janela.setResizable(false);
        janela.show();
    }

    private static String valorEnv(String nome, String padrao) {
        String valor = System.getenv(nome);
        return valor == null || valor.isBlank() ? padrao : valor;
    }

    private static WritableImage criarQr(String conteudo, int tamanho) {
        try {
            BitMatrix matriz = new QRCodeWriter().encode(conteudo, BarcodeFormat.QR_CODE, tamanho, tamanho,
                    Map.of(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M,
                           EncodeHintType.MARGIN, 1));
            WritableImage imagem = new WritableImage(matriz.getWidth(), matriz.getHeight());
            PixelWriter escritor = imagem.getPixelWriter();
            for (int x = 0; x < matriz.getWidth(); x++) {
                for (int y = 0; y < matriz.getHeight(); y++) {
                    escritor.setColor(x, y, matriz.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }
            return imagem;
        } catch (Exception e) {
            throw new IllegalStateException("Não consegui gerar o QR code", e);
        }
    }
}

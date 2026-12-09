package com.pizzaria.front;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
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
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.Map;

public final class PixDialog {

    // TROQUE pela chave Pix da pizzaria (CPF/CNPJ, e-mail, telefone ou aleatória)
    private static final String CHAVE = "15378989736";
    private static final String NOME = "Pizzaria PDV";
    private static final String CIDADE = "Sao Paulo";

    private PixDialog() {}

    public static void mostrar(BigDecimal valor) {
        String codigo = PixBrCode.gerar(CHAVE, NOME, CIDADE, valor);

        ImageView qr = new ImageView(criarQr(codigo, 300));

        TextArea texto = new TextArea(codigo);
        texto.setEditable(false);
        texto.setWrapText(true);
        texto.setPrefRowCount(4);

        Button copiar = new Button("Copiar código");
        copiar.setOnAction(e -> {
            ClipboardContent c = new ClipboardContent();
            c.putString(codigo);
            Clipboard.getSystemClipboard().setContent(c);
            copiar.setText("Copiado ✓");
        });

        Label titulo = new Label("Pix: " + Util.dinheiro(valor));
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label aviso = new Label("Confira o recebimento no app do banco e depois clique em \"Receber pagamento\".");
        aviso.setWrapText(true);

        VBox caixa = new VBox(12, titulo, qr, texto, copiar, aviso);
        caixa.setAlignment(Pos.CENTER);
        caixa.setPadding(new Insets(20));

        Stage janela = new Stage();
        janela.setTitle("Pagamento via Pix");
        janela.initModality(Modality.APPLICATION_MODAL);
        Scene cena = new Scene(caixa, 400, 620);
        cena.getStylesheets().add(PixDialog.class.getResource("/estilo.css").toExternalForm());
        janela.setScene(cena);
        janela.show();
    }

    private static WritableImage criarQr(String conteudo, int tamanho) {
        try {
            BitMatrix m = new QRCodeWriter().encode(conteudo, BarcodeFormat.QR_CODE, tamanho, tamanho,
                    Map.of(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M,
                           EncodeHintType.MARGIN, 1));
            WritableImage img = new WritableImage(m.getWidth(), m.getHeight());
            PixelWriter pw = img.getPixelWriter();
            for (int x = 0; x < m.getWidth(); x++) {
                for (int y = 0; y < m.getHeight(); y++) {
                    pw.setColor(x, y, m.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }
            return img;
        } catch (Exception e) {
            throw new IllegalStateException("Não consegui gerar o QR code", e);
        }
    }
}
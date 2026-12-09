package com.pizzaria.front;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;

/** Gera o "Pix copia e cola" (BR Code estático) localmente. */
public final class PixBrCode {

    private PixBrCode() {}

    public static String gerar(String chave, String nome, String cidade, BigDecimal valor) {
        String conta = campo("00", "br.gov.bcb.pix") + campo("01", chave);
        StringBuilder sb = new StringBuilder();
        sb.append(campo("00", "01"));
        sb.append(campo("01", "11"));
        sb.append(campo("26", conta));
        sb.append(campo("52", "0000"));
        sb.append(campo("53", "986"));
        if (valor != null && valor.signum() > 0) {
            sb.append(campo("54", valor.setScale(2, RoundingMode.HALF_UP).toPlainString()));
        }
        sb.append(campo("58", "BR"));
        sb.append(campo("59", limpar(nome, 25)));
        sb.append(campo("60", limpar(cidade, 15)));
        sb.append(campo("62", campo("05", "***")));
        sb.append("6304");
        sb.append(crc16(sb.toString()));
        return sb.toString();
    }

    private static String campo(String id, String valor) {
        return id + String.format("%02d", valor.length()) + valor;
    }

    private static String limpar(String texto, int max) {
        String s = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^A-Za-z0-9 ]", "")
                .toUpperCase();
        return s.length() > max ? s.substring(0, max) : s;
    }

   
    private static String crc16(String texto) {
        int crc = 0xFFFF;
        for (byte b : texto.getBytes(StandardCharsets.UTF_8)) {
            crc ^= (b & 0xFF) << 8;
            for (int i = 0; i < 8; i++) {
                crc = (crc & 0x8000) != 0 ? (crc << 1) ^ 0x1021 : crc << 1;
                crc &= 0xFFFF;
            }
        }
        return String.format("%04X", crc);
    }
}
 
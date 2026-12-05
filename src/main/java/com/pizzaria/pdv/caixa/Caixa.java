package com.pizzaria.pdv.caixa;

import com.pizzaria.pdv.pizza.RegraDeNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "caixa")
public class Caixa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String operador;

    @Enumerated(EnumType.STRING)
    private StatusCaixa status = StatusCaixa.ABERTO;

    @Column(name = "valor_inicial")
    private BigDecimal valorInicial;

    @Column(name = "aberto_em")
    private LocalDateTime abertoEm = LocalDateTime.now();

    @Column(name = "fechado_em")
    private LocalDateTime fechadoEm;

    @Column(name = "valor_contado")
    private BigDecimal valorContado;

    @Column(name = "valor_esperado")
    private BigDecimal valorEsperado;

    private BigDecimal diferenca;

    protected Caixa() {
    }

    public Caixa(String operador, BigDecimal valorInicial) {
        this.operador = operador;
        this.valorInicial = valorInicial;
    }

    // Diferença negativa = faltou dinheiro; positiva = sobrou.
    public void fechar(BigDecimal contado, BigDecimal esperado) {
        if (status != StatusCaixa.ABERTO) {
            throw new RegraDeNegocioException("Este caixa já está fechado");
        }
        this.status = StatusCaixa.FECHADO;
        this.fechadoEm = LocalDateTime.now();
        this.valorContado = contado;
        this.valorEsperado = esperado;
        this.diferenca = contado.subtract(esperado);
    }

    public Long getId() {
        return id;
    }

    public String getOperador() {
        return operador;
    }

    public StatusCaixa getStatus() {
        return status;
    }

    public BigDecimal getValorInicial() {
        return valorInicial;
    }

    public LocalDateTime getAbertoEm() {
        return abertoEm;
    }

    public LocalDateTime getFechadoEm() {
        return fechadoEm;
    }

    public BigDecimal getValorContado() {
        return valorContado;
    }

    public BigDecimal getValorEsperado() {
        return valorEsperado;
    }

    public BigDecimal getDiferenca() {
        return diferenca;
    }
}

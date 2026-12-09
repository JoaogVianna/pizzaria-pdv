package com.pizzaria.pdv.pedido;

import com.pizzaria.pdv.pizza.RegraDeNegocioException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TipoPedido tipo;

    @Enumerated(EnumType.STRING)
    private StatusPedido status = StatusPedido.ABERTO;

    private String observacao;

    private BigDecimal total = BigDecimal.ZERO;

    @Column(name = "criado_em")
    private LocalDateTime criadoEm = LocalDateTime.now();

    @Column(name = "cliente_nome")
    private String clienteNome;

    @Column(name = "cliente_telefone")
    private String clienteTelefone;

    @Embedded
    private Endereco endereco;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPedido> itens = new ArrayList<>();

    protected Pedido() {
    }

    public Pedido(TipoPedido tipo, String observacao) {
        this.tipo = tipo;
        this.observacao = observacao;
    }

    public void adicionarItem(ItemPedido item) {
        item.vincularA(this);
        itens.add(item);
        total = total.add(item.getSubtotal());
    }

    // Regra do delivery: sem nome, telefone e endereço completo, não cria o pedido.
    // Em BALCAO/MESA o cliente é opcional e o endereço é ignorado.
    public void definirCliente(String nome, String telefone, Endereco endereco) {
        String nomeLimpo = nome == null || nome.isBlank() ? null : nome.trim();
        String tel = normalizarTelefone(telefone);
        boolean informouTelefone = telefone != null && !telefone.isBlank();

        if (tipo == TipoPedido.DELIVERY) {
            if (nomeLimpo == null) {
                throw new RegraDeNegocioException("Delivery precisa do nome do cliente");
            }
            if (tel == null) {
                throw new RegraDeNegocioException("Delivery precisa de um telefone válido (DDD + número)");
            }
            if (endereco == null || !endereco.completo()) {
                throw new RegraDeNegocioException(
                        "Delivery precisa do endereço completo: rua, número, bairro, cidade e UF");
            }
            this.endereco = endereco.normalizado();
        } else {
            if (informouTelefone && tel == null) {
                throw new RegraDeNegocioException("Telefone inválido (use DDD + número)");
            }
            this.endereco = null;
        }
        this.clienteNome = nomeLimpo;
        this.clienteTelefone = tel;
    }

    // Guarda só números, com DDD, sem o 55. Devolve null se não tiver 10 ou 11 dígitos.
    private static String normalizarTelefone(String telefone) {
        if (telefone == null) {
            return null;
        }
        String digitos = telefone.replaceAll("\\D", "");
        if (digitos.startsWith("55") && digitos.length() >= 12) {
            digitos = digitos.substring(2);
        }
        return digitos.length() == 10 || digitos.length() == 11 ? digitos : null;
    }

    // Único jeito de mudar o status: só aceita transições válidas.
    public void mudarStatus(StatusPedido novo) {
        if (!transicaoPermitida(novo)) {
            throw new RegraDeNegocioException(
                    "Transição inválida para pedido " + tipo + ": " + status + " -> " + novo);
        }
        this.status = novo;
    }

    private boolean transicaoPermitida(StatusPedido novo) {
        return switch (status) {
            case ABERTO -> novo == StatusPedido.EM_PREPARO || novo == StatusPedido.CANCELADO;
            case EM_PREPARO -> novo == StatusPedido.PRONTO || novo == StatusPedido.CANCELADO;
            case PRONTO -> tipo == TipoPedido.DELIVERY
                    ? novo == StatusPedido.SAIU_PARA_ENTREGA
                    : novo == StatusPedido.ENTREGUE;
            case SAIU_PARA_ENTREGA -> novo == StatusPedido.ENTREGUE;
            case ENTREGUE, CANCELADO -> false;
        };
    }

    public Long getId() {
        return id;
    }

    public TipoPedido getTipo() {
        return tipo;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public String getObservacao() {
        return observacao;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public String getClienteNome() {
        return clienteNome;
    }

    public String getClienteTelefone() {
        return clienteTelefone;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }
}

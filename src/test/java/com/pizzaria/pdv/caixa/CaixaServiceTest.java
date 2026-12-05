package com.pizzaria.pdv.caixa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.pizzaria.pdv.pagamento.FormaPagamento;
import com.pizzaria.pdv.pagamento.Pagamento;
import com.pizzaria.pdv.pagamento.PagamentoRepository;
import com.pizzaria.pdv.pizza.RegraDeNegocioException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CaixaServiceTest {

    @Mock CaixaRepository caixas;
    @Mock MovimentacaoCaixaRepository movimentacoes;
    @Mock PagamentoRepository pagamentos;

    CaixaService service;
    Caixa caixa;
    List<Pagamento> pagamentosDoCaixa = new ArrayList<>();
    List<MovimentacaoCaixa> movs = new ArrayList<>();

    @BeforeEach
    void preparar() {
        service = new CaixaService(caixas, movimentacoes, pagamentos);

        caixa = new Caixa("Joao", new BigDecimal("100.00"));
        ReflectionTestUtils.setField(caixa, "id", 1L);

        when(caixas.findByStatus(StatusCaixa.ABERTO)).thenReturn(Optional.of(caixa));
        when(caixas.save(any(Caixa.class))).thenAnswer(i -> i.getArgument(0));
        when(pagamentos.findByCaixaId(1L)).thenAnswer(i -> List.copyOf(pagamentosDoCaixa));
        when(movimentacoes.findByCaixaIdOrderByCriadoEmAsc(1L)).thenAnswer(i -> List.copyOf(movs));
        when(movimentacoes.save(any(MovimentacaoCaixa.class))).thenAnswer(i -> {
            MovimentacaoCaixa m = i.getArgument(0);
            movs.add(m);
            return m;
        });
    }

    @Test
    void fechamentoCalculaEsperadoEmDinheiroEDiferenca() {
        pagamentosDoCaixa.add(new Pagamento(null, FormaPagamento.DINHEIRO,
                new BigDecimal("68.00"), new BigDecimal("100.00"), new BigDecimal("32.00")));
        pagamentosDoCaixa.add(new Pagamento(null, FormaPagamento.PIX,
                new BigDecimal("50.00"), null, BigDecimal.ZERO));
        service.movimentar(new MovimentacaoRequest(
                TipoMovimentacao.SUPRIMENTO, new BigDecimal("20.00"), "troco"));
        service.movimentar(new MovimentacaoRequest(
                TipoMovimentacao.SANGRIA, new BigDecimal("30.00"), "cofre"));

        ResumoCaixaResponse r = service.fechar(new FecharCaixaRequest(new BigDecimal("150.00")));

        // 100 inicial + 68 dinheiro + 20 suprimento - 30 sangria = 158
        assertThat(r.valorEsperadoEmDinheiro()).isEqualByComparingTo("158.00");
        assertThat(r.diferenca()).isEqualByComparingTo("-8.00");
        assertThat(r.totalRecebido()).isEqualByComparingTo("118.00");
        assertThat(r.totalPorForma().get(FormaPagamento.PIX)).isEqualByComparingTo("50.00");
        assertThat(r.totalPorForma().get(FormaPagamento.DINHEIRO)).isEqualByComparingTo("68.00");
        assertThat(r.status()).isEqualTo(StatusCaixa.FECHADO);
    }

    @Test
    void pixECartaoNaoEntramNaConferenciaDoDinheiro() {
        pagamentosDoCaixa.add(new Pagamento(null, FormaPagamento.PIX,
                new BigDecimal("500.00"), null, BigDecimal.ZERO));

        ResumoCaixaResponse r = service.fechar(new FecharCaixaRequest(new BigDecimal("100.00")));

        assertThat(r.valorEsperadoEmDinheiro()).isEqualByComparingTo("100.00");
        assertThat(r.diferenca()).isEqualByComparingTo("0.00");
    }

    @Test
    void rejeitaSegundoCaixaAberto() {
        assertThatThrownBy(() -> service.abrir(
                new AbrirCaixaRequest("Maria", new BigDecimal("50.00"))))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("caixa aberto");
    }

    @Test
    void rejeitaSangriaMaiorQueODinheiroEmCaixa() {
        assertThatThrownBy(() -> service.movimentar(new MovimentacaoRequest(
                TipoMovimentacao.SANGRIA, new BigDecimal("500.00"), "cofre")))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("dinheiro em caixa");
    }

    @Test
    void naoMovimentaSemCaixaAberto() {
        when(caixas.findByStatus(StatusCaixa.ABERTO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.movimentar(new MovimentacaoRequest(
                TipoMovimentacao.SUPRIMENTO, new BigDecimal("10.00"), "troco")))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("caixa aberto");
    }

    @Test
    void caixaFechadoNaoFechaDeNovo() {
        caixa.fechar(new BigDecimal("100.00"), new BigDecimal("100.00"));

        assertThatThrownBy(() -> caixa.fechar(BigDecimal.ZERO, BigDecimal.ZERO))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("já está fechado");
    }
}

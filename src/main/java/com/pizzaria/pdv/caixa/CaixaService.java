package com.pizzaria.pdv.caixa;

import com.pizzaria.pdv.pagamento.FormaPagamento;
import com.pizzaria.pdv.pagamento.Pagamento;
import com.pizzaria.pdv.pagamento.PagamentoRepository;
import com.pizzaria.pdv.pizza.RegraDeNegocioException;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CaixaService {

    private final CaixaRepository caixas;
    private final MovimentacaoCaixaRepository movimentacoes;
    private final PagamentoRepository pagamentos;

    public CaixaService(CaixaRepository caixas, MovimentacaoCaixaRepository movimentacoes,
                        PagamentoRepository pagamentos) {
        this.caixas = caixas;
        this.movimentacoes = movimentacoes;
        this.pagamentos = pagamentos;
    }

    @Transactional
    public ResumoCaixaResponse abrir(AbrirCaixaRequest req) {
        caixas.findByStatus(StatusCaixa.ABERTO).ifPresent(aberto -> {
            throw new RegraDeNegocioException(
                    "Já existe um caixa aberto (id " + aberto.getId() + "): feche-o antes");
        });
        Caixa caixa = caixas.save(new Caixa(req.operador(), req.valorInicial()));
        return resumo(caixa);
    }

    @Transactional(readOnly = true)
    public ResumoCaixaResponse atual() {
        return resumo(caixas.findByStatus(StatusCaixa.ABERTO)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Não há caixa aberto")));
    }

    @Transactional(readOnly = true)
    public ResumoCaixaResponse buscar(Long id) {
        return resumo(caixas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Caixa não encontrado: " + id)));
    }

    @Transactional
    public ResumoCaixaResponse movimentar(MovimentacaoRequest req) {
        Caixa caixa = exigirCaixaAberto();

        if (req.tipo() == TipoMovimentacao.SANGRIA) {
            BigDecimal emCaixa = resumo(caixa).valorEsperadoEmDinheiro();
            if (req.valor().compareTo(emCaixa) > 0) {
                throw new RegraDeNegocioException(
                        "Sangria de " + req.valor() + " é maior que o dinheiro em caixa (" + emCaixa + ")");
            }
        }

        movimentacoes.save(new MovimentacaoCaixa(caixa, req.tipo(), req.valor(), req.motivo()));
        return resumo(caixa);
    }

    // Sem save(): o caixa é gerenciado na transação e o JPA grava a mudança sozinho
    @Transactional
    public ResumoCaixaResponse fechar(FecharCaixaRequest req) {
        Caixa caixa = exigirCaixaAberto();
        BigDecimal esperado = resumo(caixa).valorEsperadoEmDinheiro();
        caixa.fechar(req.valorContado(), esperado);
        return resumo(caixa);
    }

    private Caixa exigirCaixaAberto() {
        return caixas.findByStatus(StatusCaixa.ABERTO)
                .orElseThrow(() -> new RegraDeNegocioException("Não há caixa aberto"));
    }

    private ResumoCaixaResponse resumo(Caixa c) {
        List<Pagamento> pgs = pagamentos.findByCaixaId(c.getId());
        List<MovimentacaoCaixa> movs = movimentacoes.findByCaixaIdOrderByCriadoEmAsc(c.getId());

        Map<FormaPagamento, BigDecimal> porForma = new EnumMap<>(FormaPagamento.class);
        for (FormaPagamento forma : FormaPagamento.values()) {
            porForma.put(forma, BigDecimal.ZERO);
        }
        pgs.forEach(p -> porForma.merge(p.getForma(), p.getValor(), BigDecimal::add));

        BigDecimal totalRecebido = porForma.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal suprimentos = somar(movs, TipoMovimentacao.SUPRIMENTO);
        BigDecimal sangrias = somar(movs, TipoMovimentacao.SANGRIA);

        // Só o DINHEIRO fica na gaveta: Pix e cartão não entram na conferência
        BigDecimal esperado = c.getValorInicial()
                .add(porForma.get(FormaPagamento.DINHEIRO))
                .add(suprimentos)
                .subtract(sangrias);

        return new ResumoCaixaResponse(
                c.getId(), c.getOperador(), c.getStatus(), c.getAbertoEm(), c.getFechadoEm(),
                c.getValorInicial(), porForma, totalRecebido, suprimentos, sangrias, esperado,
                c.getValorContado(), c.getDiferenca(),
                movs.stream().map(MovimentacaoResponse::de).toList());
    }

    private static BigDecimal somar(List<MovimentacaoCaixa> movs, TipoMovimentacao tipo) {
        return movs.stream()
                .filter(m -> m.getTipo() == tipo)
                .map(MovimentacaoCaixa::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

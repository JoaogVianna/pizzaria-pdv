package com.pizzaria.pdv.pizza;

import com.pizzaria.pdv.catalogo.model.Borda;
import com.pizzaria.pdv.catalogo.model.Sabor;
import com.pizzaria.pdv.catalogo.model.Tamanho;
import com.pizzaria.pdv.catalogo.repository.BordaRepository;
import com.pizzaria.pdv.catalogo.repository.PrecoSaborRepository;
import com.pizzaria.pdv.catalogo.repository.SaborRepository;
import com.pizzaria.pdv.catalogo.repository.TamanhoRepository;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// A regra de negócio mora aqui, e não no controller.
@Service
public class PrecoService {

    private final TamanhoRepository tamanhos;
    private final BordaRepository bordas;
    private final SaborRepository sabores;
    private final PrecoSaborRepository precos;

    public PrecoService(TamanhoRepository tamanhos, BordaRepository bordas,
                        SaborRepository sabores, PrecoSaborRepository precos) {
        this.tamanhos = tamanhos;
        this.bordas = bordas;
        this.sabores = sabores;
        this.precos = precos;
    }

    @Transactional(readOnly = true)
    public CalculoPizzaResponse calcular(CalculoPizzaRequest req) {
        Tamanho tamanho = tamanhos.findById(req.tamanhoId())
                .orElseThrow(() -> new RegraDeNegocioException(
                        "Tamanho não encontrado: " + req.tamanhoId()));

        List<Long> ids = req.saborIds();
        if (ids.size() > tamanho.getMaxSabores()) {
            throw new RegraDeNegocioException(
                    "A pizza " + tamanho.getNome() + " aceita no máximo "
                            + tamanho.getMaxSabores() + " sabor(es)");
        }
        if (new HashSet<>(ids).size() != ids.size()) {
            throw new RegraDeNegocioException("Sabor repetido na mesma pizza");
        }

        // findAllById não garante a ordem, por isso indexamos por id
        Map<Long, Sabor> porId = sabores.findAllById(ids).stream()
                .collect(Collectors.toMap(Sabor::getId, Function.identity()));
        if (porId.size() != ids.size()) {
            throw new RegraDeNegocioException("Algum dos sabores informados não existe");
        }

        // Meio a meio: cobra o preço do sabor mais caro
        BigDecimal precoSabores = BigDecimal.ZERO;
        for (Long id : ids) {
            Sabor sabor = porId.get(id);
            BigDecimal preco = precos
                    .findByTamanhoIdAndCategoria(tamanho.getId(), sabor.getCategoria())
                    .orElseThrow(() -> new RegraDeNegocioException(
                            "Sem preço cadastrado para " + sabor.getCategoria()
                                    + " no tamanho " + tamanho.getNome()))
                    .getPreco();
            precoSabores = precoSabores.max(preco);
        }

        String nomeBorda = "Sem borda";
        BigDecimal precoBorda = BigDecimal.ZERO;
        if (req.bordaId() != null) {
            Borda borda = bordas.findById(req.bordaId())
                    .orElseThrow(() -> new RegraDeNegocioException(
                            "Borda não encontrada: " + req.bordaId()));
            nomeBorda = borda.getNome();
            precoBorda = borda.getPrecoAdicional();
        }

        List<String> nomesSabores = ids.stream().map(id -> porId.get(id).getNome()).toList();
        return new CalculoPizzaResponse(
                tamanho.getNome(), nomesSabores, nomeBorda,
                precoSabores, precoBorda, precoSabores.add(precoBorda));
    }
}

package com.pizzaria.pdv.pizza;

import com.pizzaria.pdv.catalogo.model.Borda;
import com.pizzaria.pdv.catalogo.model.Ingrediente;
import com.pizzaria.pdv.catalogo.model.Tamanho;
import com.pizzaria.pdv.catalogo.repository.BordaRepository;
import com.pizzaria.pdv.catalogo.repository.IngredienteRepository;
import com.pizzaria.pdv.catalogo.repository.TamanhoRepository;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MontagemService {

    private final TamanhoRepository tamanhos;
    private final BordaRepository bordas;
    private final IngredienteRepository ingredientes;

    public MontagemService(TamanhoRepository tamanhos, BordaRepository bordas,
                           IngredienteRepository ingredientes) {
        this.tamanhos = tamanhos;
        this.bordas = bordas;
        this.ingredientes = ingredientes;
    }

    @Transactional(readOnly = true)
    public CalculoMontagemResponse calcular(CalculoMontagemRequest req) {
        Tamanho tamanho = tamanhos.findById(req.tamanhoId())
                .orElseThrow(() -> new RegraDeNegocioException(
                        "Tamanho não encontrado: " + req.tamanhoId()));

        List<Long> ids = req.ingredienteIds();
        if (new HashSet<>(ids).size() != ids.size()) {
            throw new RegraDeNegocioException("Ingrediente repetido na montagem");
        }

        Map<Long, Ingrediente> porId = ingredientes.findAllById(ids).stream()
                .collect(Collectors.toMap(Ingrediente::getId, Function.identity()));
        if (porId.size() != ids.size()) {
            throw new RegraDeNegocioException("Algum dos ingredientes informados não existe");
        }

        BigDecimal precoIngredientes = ids.stream()
                .map(id -> porId.get(id).getPrecoExtra())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String nomeBorda = "Sem borda";
        BigDecimal precoBorda = BigDecimal.ZERO;
        if (req.bordaId() != null) {
            Borda borda = bordas.findById(req.bordaId())
                    .orElseThrow(() -> new RegraDeNegocioException(
                            "Borda não encontrada: " + req.bordaId()));
            nomeBorda = borda.getNome();
            precoBorda = borda.getPrecoAdicional();
        }

        BigDecimal precoBase = tamanho.getPrecoBaseMontagem();
        List<String> nomes = ids.stream().map(id -> porId.get(id).getNome()).toList();
        return new CalculoMontagemResponse(
                tamanho.getNome(), nomes, nomeBorda, precoBase, precoIngredientes, precoBorda,
                precoBase.add(precoIngredientes).add(precoBorda));
    }
}

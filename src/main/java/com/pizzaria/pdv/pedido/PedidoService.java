package com.pizzaria.pdv.pedido;

import com.pizzaria.pdv.catalogo.model.Borda;
import com.pizzaria.pdv.catalogo.model.Tamanho;
import com.pizzaria.pdv.catalogo.repository.BordaRepository;
import com.pizzaria.pdv.catalogo.repository.IngredienteRepository;
import com.pizzaria.pdv.catalogo.repository.SaborRepository;
import com.pizzaria.pdv.catalogo.repository.TamanhoRepository;
import com.pizzaria.pdv.pizza.CalculoMontagemRequest;
import com.pizzaria.pdv.pizza.CalculoPizzaRequest;
import com.pizzaria.pdv.pizza.MontagemService;
import com.pizzaria.pdv.pizza.PrecoService;
import com.pizzaria.pdv.pizza.RegraDeNegocioException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PedidoService {

    private final PedidoRepository pedidos;
    private final PrecoService precoService;
    private final MontagemService montagemService;
    private final TamanhoRepository tamanhos;
    private final BordaRepository bordas;
    private final SaborRepository sabores;
    private final IngredienteRepository ingredientes;

    public PedidoService(PedidoRepository pedidos, PrecoService precoService,
                         MontagemService montagemService, TamanhoRepository tamanhos,
                         BordaRepository bordas, SaborRepository sabores,
                         IngredienteRepository ingredientes) {
        this.pedidos = pedidos;
        this.precoService = precoService;
        this.montagemService = montagemService;
        this.tamanhos = tamanhos;
        this.bordas = bordas;
        this.sabores = sabores;
        this.ingredientes = ingredientes;
    }

    // Tudo ou nada: se qualquer item for inválido, nada é salvo.
    @Transactional
    public PedidoResponse criar(CriarPedidoRequest req) {
        Pedido pedido = new Pedido(req.tipo(), req.observacao());
        pedido.definirCliente(req.clienteNome(), req.clienteTelefone(), req.endereco());
        for (ItemPedidoRequest item : req.itens()) {
            pedido.adicionarItem(montarItem(item));
        }
        return PedidoResponse.de(pedidos.save(pedido));
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscar(Long id) {
        Pedido pedido = pedidos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pedido não encontrado: " + id));
        return PedidoResponse.de(pedido);
    }

    private ItemPedido montarItem(ItemPedidoRequest i) {
        List<Long> saborIds = i.saborIds() == null ? List.of() : i.saborIds();
        List<Long> ingredienteIds = i.ingredienteIds() == null ? List.of() : i.ingredienteIds();

        // O preço sai dos MESMOS serviços do cálculo: uma regra só, sem duplicar
        BigDecimal precoUnitario;
        if (i.modo() == ModoPizza.PRONTA) {
            if (saborIds.isEmpty()) {
                throw new RegraDeNegocioException("Pizza PRONTA precisa de ao menos um sabor");
            }
            if (!ingredienteIds.isEmpty()) {
                throw new RegraDeNegocioException("Pizza PRONTA não aceita ingredientes avulsos");
            }
            precoUnitario = precoService
                    .calcular(new CalculoPizzaRequest(i.tamanhoId(), i.bordaId(), saborIds))
                    .total();
        } else {
            if (ingredienteIds.isEmpty()) {
                throw new RegraDeNegocioException("Pizza MONTADA precisa de ao menos um ingrediente");
            }
            if (!saborIds.isEmpty()) {
                throw new RegraDeNegocioException("Pizza MONTADA não aceita sabores prontos");
            }
            precoUnitario = montagemService
                    .calcular(new CalculoMontagemRequest(i.tamanhoId(), i.bordaId(), ingredienteIds))
                    .total();
        }

        // Os cálculos acima já garantiram que tudo existe
        Tamanho tamanho = tamanhos.findById(i.tamanhoId())
                .orElseThrow(() -> new RegraDeNegocioException("Tamanho não encontrado"));
        Borda borda = i.bordaId() == null ? null : bordas.findById(i.bordaId())
                .orElseThrow(() -> new RegraDeNegocioException("Borda não encontrada"));

        ItemPedido item = new ItemPedido(
                i.modo(), tamanho, borda, i.quantidade(), precoUnitario, i.observacao());
        if (i.modo() == ModoPizza.PRONTA) {
            item.getSabores().addAll(sabores.findAllById(saborIds));
        } else {
            item.getIngredientes().addAll(ingredientes.findAllById(ingredienteIds));
        }
        return item;
    }
}

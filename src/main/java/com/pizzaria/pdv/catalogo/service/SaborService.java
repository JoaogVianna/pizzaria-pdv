package com.pizzaria.pdv.catalogo.service;

import com.pizzaria.pdv.catalogo.controller.SaborRequest;
import com.pizzaria.pdv.catalogo.controller.SaborResponse;
import com.pizzaria.pdv.catalogo.model.Ingrediente;
import com.pizzaria.pdv.catalogo.model.Sabor;
import com.pizzaria.pdv.catalogo.repository.IngredienteRepository;
import com.pizzaria.pdv.catalogo.repository.SaborRepository;
import com.pizzaria.pdv.pizza.RegraDeNegocioException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SaborService {

    private final SaborRepository repository;
    private final IngredienteRepository ingredientes;

    public SaborService(SaborRepository repository, IngredienteRepository ingredientes) {
        this.repository = repository;
        this.ingredientes = ingredientes;
    }

    @Transactional(readOnly = true)
    public List<SaborResponse> listar() {
        return repository.findAllByOrderByNome().stream().map(SaborResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public SaborResponse buscar(Long id) {
        return SaborResponse.de(buscarOuFalhar(id));
    }

    @Transactional
    public SaborResponse criar(SaborRequest req) {
        String nome = req.nome().trim();
        if (repository.existsByNomeIgnoreCase(nome)) {
            throw new RegraDeNegocioException("Já existe um sabor chamado '" + nome + "'");
        }
        Sabor sabor = new Sabor(nome, req.categoria());
        sabor.getIngredientes().addAll(buscarIngredientes(req.ingredienteIds()));
        return SaborResponse.de(repository.save(sabor));
    }

    @Transactional
    public SaborResponse atualizar(Long id, SaborRequest req) {
        Sabor sabor = buscarOuFalhar(id);
        String nome = req.nome().trim();
        if (repository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new RegraDeNegocioException("Já existe outro sabor chamado '" + nome + "'");
        }
        sabor.atualizar(nome, req.categoria(), buscarIngredientes(req.ingredienteIds()));
        return SaborResponse.de(sabor);
    }

    @Transactional
    public void excluir(Long id) {
        Sabor sabor = buscarOuFalhar(id);
        try {
            repository.delete(sabor);
            repository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new RegraDeNegocioException(
                    "O sabor '" + sabor.getNome() + "' já foi usado em pedidos e não pode ser excluído");
        }
    }

    private Set<Ingrediente> buscarIngredientes(List<Long> ids) {
        Set<Long> unicos = new LinkedHashSet<>(ids);
        List<Ingrediente> achados = ingredientes.findAllById(unicos);

        if (achados.size() < unicos.size()) {
            Set<Long> idsAchados = new LinkedHashSet<>();
            for (Ingrediente i : achados) {
                idsAchados.add(i.getId());
            }
            for (Long id : unicos) {
                if (!idsAchados.contains(id)) {
                    throw new RegraDeNegocioException("Ingrediente não encontrado: " + id);
                }
            }
        }
        return new LinkedHashSet<>(achados);
    }

    private Sabor buscarOuFalhar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Sabor não encontrado: " + id));
    }
}

package com.pizzaria.pdv.catalogo.service;

import com.pizzaria.pdv.catalogo.controller.IngredienteRequest;
import com.pizzaria.pdv.catalogo.controller.IngredienteResponse;
import com.pizzaria.pdv.catalogo.model.Ingrediente;
import com.pizzaria.pdv.catalogo.repository.IngredienteRepository;
import com.pizzaria.pdv.pizza.RegraDeNegocioException;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class IngredienteService {

    private final IngredienteRepository repository;

    public IngredienteService(IngredienteRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<IngredienteResponse> listar() {
        return repository.findAll(Sort.by("nome")).stream().map(IngredienteResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public IngredienteResponse buscar(Long id) {
        return IngredienteResponse.de(buscarOuFalhar(id));
    }

    @Transactional
    public IngredienteResponse criar(IngredienteRequest req) {
        String nome = req.nome().trim();
        if (repository.existsByNomeIgnoreCase(nome)) {
            throw new RegraDeNegocioException("Já existe um ingrediente chamado '" + nome + "'");
        }
        return IngredienteResponse.de(repository.save(new Ingrediente(nome, req.precoExtra())));
    }

    @Transactional
    public IngredienteResponse atualizar(Long id, IngredienteRequest req) {
        Ingrediente ingrediente = buscarOuFalhar(id);
        String nome = req.nome().trim();
        if (repository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new RegraDeNegocioException("Já existe outro ingrediente chamado '" + nome + "'");
        }
        ingrediente.atualizar(nome, req.precoExtra());
        return IngredienteResponse.de(ingrediente);
    }

    @Transactional
    public void excluir(Long id) {
        Ingrediente ingrediente = buscarOuFalhar(id);
        try {
            repository.delete(ingrediente);
            repository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new RegraDeNegocioException("O ingrediente '" + ingrediente.getNome()
                    + "' está em sabores ou pedidos e não pode ser excluído");
        }
    }

    private Ingrediente buscarOuFalhar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Ingrediente não encontrado: " + id));
    }
}

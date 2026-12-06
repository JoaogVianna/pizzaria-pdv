package com.pizzaria.pdv.catalogo.service;

import com.pizzaria.pdv.catalogo.controller.TamanhoRequest;
import com.pizzaria.pdv.catalogo.controller.TamanhoResponse;
import com.pizzaria.pdv.catalogo.model.Tamanho;
import com.pizzaria.pdv.catalogo.repository.TamanhoRepository;
import com.pizzaria.pdv.pizza.RegraDeNegocioException;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TamanhoService {

    private final TamanhoRepository repository;

    public TamanhoService(TamanhoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<TamanhoResponse> listar() {
        return repository.findAll(Sort.by("id")).stream().map(TamanhoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public TamanhoResponse buscar(Long id) {
        return TamanhoResponse.de(buscarOuFalhar(id));
    }

    @Transactional
    public TamanhoResponse criar(TamanhoRequest req) {
        String nome = req.nome().trim();
        if (repository.existsByNomeIgnoreCase(nome)) {
            throw new RegraDeNegocioException("Já existe um tamanho chamado '" + nome + "'");
        }
        Tamanho tamanho = new Tamanho(nome, req.fatias(), req.maxSabores(), req.precoBaseMontagem());
        return TamanhoResponse.de(repository.save(tamanho));
    }

    @Transactional
    public TamanhoResponse atualizar(Long id, TamanhoRequest req) {
        Tamanho tamanho = buscarOuFalhar(id);
        String nome = req.nome().trim();
        if (repository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new RegraDeNegocioException("Já existe outro tamanho chamado '" + nome + "'");
        }
        tamanho.atualizar(nome, req.fatias(), req.maxSabores(), req.precoBaseMontagem());
        return TamanhoResponse.de(tamanho);
    }

    @Transactional
    public void excluir(Long id) {
        Tamanho tamanho = buscarOuFalhar(id);
        try {
            repository.delete(tamanho);
            repository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new RegraDeNegocioException("O tamanho '" + tamanho.getNome()
                    + "' tem preços cadastrados ou já foi usado em pedidos e não pode ser excluído");
        }
    }

    private Tamanho buscarOuFalhar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tamanho não encontrado: " + id));
    }
}

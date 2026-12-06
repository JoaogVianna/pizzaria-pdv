package com.pizzaria.pdv.catalogo.service;

import com.pizzaria.pdv.catalogo.controller.BordaRequest;
import com.pizzaria.pdv.catalogo.controller.BordaResponse;
import com.pizzaria.pdv.catalogo.model.Borda;
import com.pizzaria.pdv.catalogo.repository.BordaRepository;
import com.pizzaria.pdv.pizza.RegraDeNegocioException;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BordaService {

    private final BordaRepository repository;

    public BordaService(BordaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<BordaResponse> listar() {
        return repository.findAll(Sort.by("id")).stream().map(BordaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public BordaResponse buscar(Long id) {
        return BordaResponse.de(buscarOuFalhar(id));
    }

    @Transactional
    public BordaResponse criar(BordaRequest req) {
        String nome = req.nome().trim();
        if (repository.existsByNomeIgnoreCase(nome)) {
            throw new RegraDeNegocioException("Já existe uma borda chamada '" + nome + "'");
        }
        return BordaResponse.de(repository.save(new Borda(nome, req.precoAdicional())));
    }

    // Sem save(): a borda é gerenciada na transação e o JPA grava a mudança sozinho
    @Transactional
    public BordaResponse atualizar(Long id, BordaRequest req) {
        Borda borda = buscarOuFalhar(id);
        String nome = req.nome().trim();
        if (repository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new RegraDeNegocioException("Já existe outra borda chamada '" + nome + "'");
        }
        borda.atualizar(nome, req.precoAdicional());
        return BordaResponse.de(borda);
    }

    @Transactional
    public void excluir(Long id) {
        Borda borda = buscarOuFalhar(id);
        try {
            repository.delete(borda);
            // flush força o DELETE agora; se a borda estiver em algum pedido, o erro aparece aqui
            repository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new RegraDeNegocioException(
                    "A borda '" + borda.getNome() + "' já foi usada em pedidos e não pode ser excluída");
        }
    }

    private Borda buscarOuFalhar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Borda não encontrada: " + id));
    }
}

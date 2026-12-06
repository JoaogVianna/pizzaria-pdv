package com.pizzaria.pdv.catalogo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pizzaria.pdv.catalogo.controller.BordaRequest;
import com.pizzaria.pdv.catalogo.controller.BordaResponse;
import com.pizzaria.pdv.catalogo.model.Borda;
import com.pizzaria.pdv.catalogo.repository.BordaRepository;
import com.pizzaria.pdv.catalogo.service.BordaService;
import com.pizzaria.pdv.pizza.RegraDeNegocioException;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class BordaServiceTest {

    @Mock BordaRepository repository;

    BordaService service;
    Borda catupiry;

    @BeforeEach
    void preparar() {
        service = new BordaService(repository);
        catupiry = new Borda("Catupiry", new BigDecimal("8.00"));
        ReflectionTestUtils.setField(catupiry, "id", 2L);
    }

    @Test
    void criaBordaNovaSemEspacosNasPontas() {
        when(repository.existsByNomeIgnoreCase("Cream cheese")).thenReturn(false);
        when(repository.save(any(Borda.class))).thenAnswer(i -> i.getArgument(0));

        BordaResponse r = service.criar(new BordaRequest("  Cream cheese ", new BigDecimal("9.00")));

        assertThat(r.nome()).isEqualTo("Cream cheese");
        assertThat(r.precoAdicional()).isEqualByComparingTo("9.00");
    }

    @Test
    void rejeitaNomeDuplicadoAoCriar() {
        when(repository.existsByNomeIgnoreCase("catupiry")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(new BordaRequest("catupiry", BigDecimal.ONE)))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("Já existe");
    }

    @Test
    void atualizaNomeEPreco() {
        when(repository.findById(2L)).thenReturn(Optional.of(catupiry));
        when(repository.existsByNomeIgnoreCaseAndIdNot("Catupiry Premium", 2L)).thenReturn(false);

        BordaResponse r = service.atualizar(2L,
                new BordaRequest("Catupiry Premium", new BigDecimal("10.00")));

        assertThat(r.nome()).isEqualTo("Catupiry Premium");
        assertThat(catupiry.getPrecoAdicional()).isEqualByComparingTo("10.00");
    }

    @Test
    void rejeitaNomeDeOutraBordaAoAtualizar() {
        when(repository.findById(2L)).thenReturn(Optional.of(catupiry));
        when(repository.existsByNomeIgnoreCaseAndIdNot("Cheddar", 2L)).thenReturn(true);

        assertThatThrownBy(() -> service.atualizar(2L, new BordaRequest("Cheddar", BigDecimal.ONE)))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("outra borda");
    }

    @Test
    void naoExcluiBordaEmUso() {
        when(repository.findById(2L)).thenReturn(Optional.of(catupiry));
        doThrow(new DataIntegrityViolationException("fk")).when(repository).flush();

        assertThatThrownBy(() -> service.excluir(2L))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("não pode ser excluída");
    }

    @Test
    void excluiBordaLivre() {
        when(repository.findById(2L)).thenReturn(Optional.of(catupiry));

        service.excluir(2L);

        verify(repository).delete(catupiry);
    }

    @Test
    void buscarInexistenteDa404() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscar(99L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404");
    }
}

package com.pizzaria.pdv.catalogo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import com.pizzaria.pdv.catalogo.controller.IngredienteRequest;
import com.pizzaria.pdv.catalogo.controller.IngredienteResponse;
import com.pizzaria.pdv.catalogo.model.Ingrediente;
import com.pizzaria.pdv.catalogo.repository.IngredienteRepository;
import com.pizzaria.pdv.catalogo.service.IngredienteService;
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

@ExtendWith(MockitoExtension.class)
class IngredienteServiceTest {

    @Mock IngredienteRepository repository;

    IngredienteService service;
    Ingrediente bacon;

    @BeforeEach
    void preparar() {
        service = new IngredienteService(repository);
        bacon = new Ingrediente("Bacon", new BigDecimal("6.00"));
        ReflectionTestUtils.setField(bacon, "id", 5L);
    }

    @Test
    void rejeitaNomeDuplicadoAoCriar() {
        when(repository.existsByNomeIgnoreCase("bacon")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(new IngredienteRequest("bacon", BigDecimal.ONE)))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("Já existe");
    }

    @Test
    void atualizaPrecoExtra() {
        when(repository.findById(5L)).thenReturn(Optional.of(bacon));
        when(repository.existsByNomeIgnoreCaseAndIdNot("Bacon", 5L)).thenReturn(false);

        IngredienteResponse r = service.atualizar(5L,
                new IngredienteRequest("Bacon", new BigDecimal("7.50")));

        assertThat(r.precoExtra()).isEqualByComparingTo("7.50");
    }

    @Test
    void naoExcluiIngredienteEmUso() {
        when(repository.findById(5L)).thenReturn(Optional.of(bacon));
        doThrow(new DataIntegrityViolationException("fk")).when(repository).flush();

        assertThatThrownBy(() -> service.excluir(5L))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("não pode ser excluído");
    }
}

package com.pizzaria.pdv.catalogo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pizzaria.pdv.catalogo.controller.TamanhoRequest;
import com.pizzaria.pdv.catalogo.controller.TamanhoResponse;
import com.pizzaria.pdv.catalogo.model.Tamanho;
import com.pizzaria.pdv.catalogo.repository.TamanhoRepository;
import com.pizzaria.pdv.catalogo.service.TamanhoService;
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
class TamanhoServiceTest {

    @Mock TamanhoRepository repository;

    TamanhoService service;
    Tamanho grande;

    @BeforeEach
    void preparar() {
        service = new TamanhoService(repository);
        grande = new Tamanho("Grande", 8, 2, new BigDecimal("40.00"));
        ReflectionTestUtils.setField(grande, "id", 3L);
    }

    @Test
    void criaTamanhoNovo() {
        when(repository.save(any(Tamanho.class))).thenAnswer(i -> i.getArgument(0));

        TamanhoResponse r = service.criar(
                new TamanhoRequest(" Familia ", 16, 4, new BigDecimal("90.00")));

        assertThat(r.nome()).isEqualTo("Familia");
        assertThat(r.fatias()).isEqualTo(16);
        assertThat(r.maxSabores()).isEqualTo(4);
    }

    @Test
    void rejeitaNomeDuplicadoAoCriar() {
        when(repository.existsByNomeIgnoreCase("grande")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(
                new TamanhoRequest("grande", 8, 2, BigDecimal.TEN)))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("Já existe");
    }

    @Test
    void atualizaTodosOsCampos() {
        when(repository.findById(3L)).thenReturn(Optional.of(grande));

        TamanhoResponse r = service.atualizar(3L,
                new TamanhoRequest("Grandão", 10, 3, new BigDecimal("55.00")));

        assertThat(r.nome()).isEqualTo("Grandão");
        assertThat(grande.getFatias()).isEqualTo(10);
        assertThat(grande.getMaxSabores()).isEqualTo(3);
        assertThat(grande.getPrecoBaseMontagem()).isEqualByComparingTo("55.00");
    }

    @Test
    void rejeitaNomeDeOutroTamanhoAoAtualizar() {
        when(repository.findById(3L)).thenReturn(Optional.of(grande));
        when(repository.existsByNomeIgnoreCaseAndIdNot("Media", 3L)).thenReturn(true);

        assertThatThrownBy(() -> service.atualizar(3L,
                new TamanhoRequest("Media", 8, 2, BigDecimal.TEN)))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("outro tamanho");
    }

    @Test
    void naoExcluiTamanhoEmUso() {
        when(repository.findById(3L)).thenReturn(Optional.of(grande));
        doThrow(new DataIntegrityViolationException("fk")).when(repository).flush();

        assertThatThrownBy(() -> service.excluir(3L))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("não pode ser excluído");
    }

    @Test
    void excluiTamanhoLivre() {
        when(repository.findById(3L)).thenReturn(Optional.of(grande));

        service.excluir(3L);

        verify(repository).delete(grande);
    }
}

package com.pizzaria.pdv.pizza;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.pizzaria.pdv.catalogo.model.Borda;
import com.pizzaria.pdv.catalogo.model.Ingrediente;
import com.pizzaria.pdv.catalogo.model.Tamanho;
import com.pizzaria.pdv.catalogo.repository.BordaRepository;
import com.pizzaria.pdv.catalogo.repository.IngredienteRepository;
import com.pizzaria.pdv.catalogo.repository.TamanhoRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class MontagemServiceTest {

    @Mock TamanhoRepository tamanhos;
    @Mock BordaRepository bordas;
    @Mock IngredienteRepository ingredientes;

    MontagemService service;

    @BeforeEach
    void criarServico() {
        service = new MontagemService(tamanhos, bordas, ingredientes);
    }

    @Test
    void somaBaseMaisIngredientesMaisBorda() {
        Tamanho grande = comId(new Tamanho("Grande", 8, 3, new BigDecimal("42.00")), 3L);
        Ingrediente molho = comId(new Ingrediente("Molho de tomate", new BigDecimal("0.00")), 1L);
        Ingrediente mussarela = comId(new Ingrediente("Mussarela", new BigDecimal("6.00")), 2L);
        Ingrediente bacon = comId(new Ingrediente("Bacon", new BigDecimal("6.00")), 7L);
        Ingrediente cebola = comId(new Ingrediente("Cebola", new BigDecimal("2.00")), 8L);
        Borda cheddar = comId(new Borda("Cheddar", new BigDecimal("8.00")), 3L);

        when(tamanhos.findById(3L)).thenReturn(Optional.of(grande));
        when(ingredientes.findAllById(List.of(1L, 2L, 7L, 8L)))
                .thenReturn(List.of(cebola, bacon, mussarela, molho));
        when(bordas.findById(3L)).thenReturn(Optional.of(cheddar));

        CalculoMontagemResponse r = service.calcular(
                new CalculoMontagemRequest(3L, 3L, List.of(1L, 2L, 7L, 8L)));

        assertThat(r.precoBase()).isEqualByComparingTo("42.00");
        assertThat(r.precoIngredientes()).isEqualByComparingTo("14.00");
        assertThat(r.precoBorda()).isEqualByComparingTo("8.00");
        assertThat(r.total()).isEqualByComparingTo("64.00");
        assertThat(r.ingredientes())
                .containsExactly("Molho de tomate", "Mussarela", "Bacon", "Cebola");
    }

    @Test
    void rejeitaIngredienteInexistente() {
        Tamanho grande = comId(new Tamanho("Grande", 8, 3, new BigDecimal("42.00")), 3L);
        Ingrediente molho = comId(new Ingrediente("Molho de tomate", new BigDecimal("0.00")), 1L);

        when(tamanhos.findById(3L)).thenReturn(Optional.of(grande));
        // pediu o 1 e o 999, mas só o 1 existe
        when(ingredientes.findAllById(List.of(1L, 999L))).thenReturn(List.of(molho));

        assertThatThrownBy(() -> service.calcular(
                new CalculoMontagemRequest(3L, null, List.of(1L, 999L))))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("não existe");
    }

    @Test
    void rejeitaIngredienteRepetido() {
        Tamanho grande = comId(new Tamanho("Grande", 8, 3, new BigDecimal("42.00")), 3L);
        when(tamanhos.findById(3L)).thenReturn(Optional.of(grande));

        assertThatThrownBy(() -> service.calcular(
                new CalculoMontagemRequest(3L, null, List.of(2L, 2L))))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("repetido");
    }

    private static <T> T comId(T entidade, long id) {
        ReflectionTestUtils.setField(entidade, "id", id);
        return entidade;
    }
}

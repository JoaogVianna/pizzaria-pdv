package com.pizzaria.pdv.pizza;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.pizzaria.pdv.catalogo.model.Borda;
import com.pizzaria.pdv.catalogo.model.CategoriaSabor;
import com.pizzaria.pdv.catalogo.model.PrecoSabor;
import com.pizzaria.pdv.catalogo.model.Sabor;
import com.pizzaria.pdv.catalogo.model.Tamanho;
import com.pizzaria.pdv.catalogo.repository.BordaRepository;
import com.pizzaria.pdv.catalogo.repository.PrecoSaborRepository;
import com.pizzaria.pdv.catalogo.repository.SaborRepository;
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

// Teste unitário: os repositórios são falsos (mocks), então não precisa de banco.
@ExtendWith(MockitoExtension.class)
class PrecoServiceTest {

    @Mock TamanhoRepository tamanhos;
    @Mock BordaRepository bordas;
    @Mock SaborRepository sabores;
    @Mock PrecoSaborRepository precos;

    PrecoService service;

    @BeforeEach
    void criarServico() {
        service = new PrecoService(tamanhos, bordas, sabores, precos);
    }

    @Test
    void meioAMeioCobraOSaborMaisCaroMaisABorda() {
        Tamanho grande = comId(new Tamanho("Grande", 8, 3, new BigDecimal("42.00")), 3L);
        Sabor mussarela = comId(new Sabor("Mussarela", CategoriaSabor.TRADICIONAL), 1L);
        Sabor frango = comId(new Sabor("Frango com Catupiry", CategoriaSabor.ESPECIAL), 4L);
        Borda catupiry = comId(new Borda("Catupiry", new BigDecimal("8.00")), 2L);

        PrecoSabor precoEspecial = precoDe("60.00");
        PrecoSabor precoTradicional = precoDe("52.00");

        when(tamanhos.findById(3L)).thenReturn(Optional.of(grande));
        // o repositório devolve em ordem diferente da pedida, de propósito
        when(sabores.findAllById(List.of(4L, 1L))).thenReturn(List.of(mussarela, frango));
        when(precos.findByTamanhoIdAndCategoria(3L, CategoriaSabor.ESPECIAL))
                .thenReturn(Optional.of(precoEspecial));
        when(precos.findByTamanhoIdAndCategoria(3L, CategoriaSabor.TRADICIONAL))
                .thenReturn(Optional.of(precoTradicional));
        when(bordas.findById(2L)).thenReturn(Optional.of(catupiry));

        CalculoPizzaResponse r = service.calcular(new CalculoPizzaRequest(3L, 2L, List.of(4L, 1L)));

        assertThat(r.precoSabores()).isEqualByComparingTo("60.00");
        assertThat(r.precoBorda()).isEqualByComparingTo("8.00");
        assertThat(r.total()).isEqualByComparingTo("68.00");
        assertThat(r.sabores()).containsExactly("Frango com Catupiry", "Mussarela");
    }

    @Test
    void semBordaNaoSomaNada() {
        Tamanho media = comId(new Tamanho("Media", 6, 2, new BigDecimal("34.00")), 2L);
        Sabor calabresa = comId(new Sabor("Calabresa", CategoriaSabor.TRADICIONAL), 2L);
        PrecoSabor precoTradicional = precoDe("42.00");

        when(tamanhos.findById(2L)).thenReturn(Optional.of(media));
        when(sabores.findAllById(List.of(2L))).thenReturn(List.of(calabresa));
        when(precos.findByTamanhoIdAndCategoria(2L, CategoriaSabor.TRADICIONAL))
                .thenReturn(Optional.of(precoTradicional));

        CalculoPizzaResponse r = service.calcular(new CalculoPizzaRequest(2L, null, List.of(2L)));

        assertThat(r.borda()).isEqualTo("Sem borda");
        assertThat(r.total()).isEqualByComparingTo("42.00");
    }

    @Test
    void rejeitaMaisSaboresQueOTamanhoAceita() {
        Tamanho broto = comId(new Tamanho("Broto", 4, 1, new BigDecimal("22.00")), 1L);
        when(tamanhos.findById(1L)).thenReturn(Optional.of(broto));

        assertThatThrownBy(() -> service.calcular(new CalculoPizzaRequest(1L, null, List.of(4L, 1L))))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("no máximo 1");
    }

    @Test
    void rejeitaSaborRepetido() {
        Tamanho grande = comId(new Tamanho("Grande", 8, 3, new BigDecimal("42.00")), 3L);
        when(tamanhos.findById(3L)).thenReturn(Optional.of(grande));

        assertThatThrownBy(() -> service.calcular(new CalculoPizzaRequest(3L, null, List.of(1L, 1L))))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("repetido");
    }

    @Test
    void rejeitaTamanhoInexistente() {
        when(tamanhos.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.calcular(new CalculoPizzaRequest(99L, null, List.of(1L))))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("Tamanho não encontrado");
    }

    // As entidades não têm setter de id (de propósito), então o teste usa reflexão.
    private static <T> T comId(T entidade, long id) {
        ReflectionTestUtils.setField(entidade, "id", id);
        return entidade;
    }

    // PrecoSabor não tem construtor público, então usamos um mock só para o getPreco().
    // Criamos antes do when(...) da linha de baixo, porque o Mockito não aceita
    // um mock sendo configurado dentro de outra configuração.
    private static PrecoSabor precoDe(String valor) {
        PrecoSabor p = mock(PrecoSabor.class);
        when(p.getPreco()).thenReturn(new BigDecimal(valor));
        return p;
    }
}

package com.pizzaria.pdv.pizza;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pizzas")
public class PizzaController {

    private final PrecoService precoService;
    private final MontagemService montagemService;

    public PizzaController(PrecoService precoService, MontagemService montagemService) {
        this.precoService = precoService;
        this.montagemService = montagemService;
    }

    @PostMapping("/calcular")
    public CalculoPizzaResponse calcular(@Valid @RequestBody CalculoPizzaRequest request) {
        return precoService.calcular(request);
    }

    @PostMapping("/calcular-montagem")
    public CalculoMontagemResponse calcularMontagem(
            @Valid @RequestBody CalculoMontagemRequest request) {
        return montagemService.calcular(request);
    }
}

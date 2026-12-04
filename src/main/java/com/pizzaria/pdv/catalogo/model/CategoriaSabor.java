package com.pizzaria.pdv.catalogo.model;

// No banco é texto ('TRADICIONAL'...), no Java é um tipo fechado:
// o compilador impede você de digitar uma categoria que não existe.
public enum CategoriaSabor {
    TRADICIONAL,
    ESPECIAL,
    DOCE
}

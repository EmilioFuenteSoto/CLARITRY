package com.emi.claritry.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Resultado {

    VICTORIA("Victoria", "etiqueta-victoria"),
    DERROTA("Derrota", "etiqueta-derrota"),
    EMPATE("Empate", "etiqueta-empate");

    private final String etiqueta;
    private final String claseCss;
}

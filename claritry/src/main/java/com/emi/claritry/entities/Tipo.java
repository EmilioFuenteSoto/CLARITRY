package com.emi.claritry.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Tipo {

    PIEDRA("Piedra", "es-piedra", "/img/criaturas/imagen-defecto-planta.webp"),
    PAPEL("Papel", "es-papel", "/img/criaturas/imagen-defecto-agua.webp"),
    TIJERA("Tijera", "es-tijera", "/img/criaturas/imagen-defecto-fuego.webp");

    private final String etiqueta;      
    private final String claseCss;      
    private final String imagenDefecto; 

    public boolean vence(Tipo otro){
        return (this == PIEDRA && otro == TIJERA) || (this == TIJERA && otro == PAPEL) || (this == PAPEL && otro == PIEDRA);
    }

    
}

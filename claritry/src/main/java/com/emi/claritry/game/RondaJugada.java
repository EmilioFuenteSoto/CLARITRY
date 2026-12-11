package com.emi.claritry.game;

import java.util.List;

import com.emi.claritry.entities.Resultado;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter 
@AllArgsConstructor 
public class RondaJugada {
    private final int numero;
    private final List<Enfrentamiento> enfrentamientos;
    private final Resultado resultado;
    private final String explicacion;
}

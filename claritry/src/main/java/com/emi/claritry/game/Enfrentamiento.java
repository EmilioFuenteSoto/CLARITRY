package com.emi.claritry.game;

import com.emi.claritry.entities.Carta;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Enfrentamiento {
    private final Carta cartaJugador;
    private final Carta cartaRival;
    private final double vidaJugador;
    private final double vidaRival;
    private final String explicacion;

    public String getTextoVidaJugador() {
        return MotorCombate.num(vidaJugador);
    }

    public String getTextoVidaRival() {
        return MotorCombate.num(vidaRival);
    }

}

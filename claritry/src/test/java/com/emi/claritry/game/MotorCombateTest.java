package com.emi.claritry.game;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.emi.claritry.entities.Carta;
import com.emi.claritry.entities.Tipo;

//Clase de testeo, no mires pablo, y si ves algo mal ha sido claudia yo no (si ves algo bien sí que he sido yo)
class MotorCombateTest {

    private Carta carta(Tipo tipo, int valor) {
        Carta c = new Carta();
        c.setNombre(tipo + " " + valor);
        c.setTipo(tipo);
        c.setValor(valor);
        return c;
    }

    @Test
    void tijeraGanaAPapel() {
        Enfrentamiento e = MotorCombate.resolver(carta(Tipo.TIJERA, 7), carta(Tipo.PAPEL, 7), 20, 20);
        assertEquals(20, e.getVidaJugador());
        assertEquals(13, e.getVidaRival());
    }

    @Test
    void mismoTipoActuanALaMitad() {
        Enfrentamiento e = MotorCombate.resolver(carta(Tipo.TIJERA, 8), carta(Tipo.TIJERA, 6), 20, 20);
        assertEquals(17, e.getVidaJugador());   // recibo 6 / 2 = 3
        assertEquals(16, e.getVidaRival());     // recibe 8 / 2 = 4
    }

    @Test
    void curacionSobranteEsDano() {
        // Papel 8 gana a Piedra: curo 8 con 15 de vida → 23 → me quedo en 20 y sobran 3 de daño
        Enfrentamiento e = MotorCombate.resolver(carta(Tipo.PAPEL, 8), carta(Tipo.PIEDRA, 6), 15, 20);
        assertEquals(20, e.getVidaJugador());
        assertEquals(17, e.getVidaRival());
    }

    @Test
    void piedraHaceMitadYMitad() {
        // Piedra 6 gana a Tijera: 3 de daño y 3 de cura (con 18 de vida sobra 1)
        Enfrentamiento e = MotorCombate.resolver(carta(Tipo.PIEDRA, 6), carta(Tipo.TIJERA, 4), 18, 20);
        assertEquals(20, e.getVidaJugador());
        assertEquals(16, e.getVidaRival());     // 3 + 1 sobrante
    }
}
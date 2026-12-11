package com.emi.claritry.game;

import java.util.ArrayList;
import java.util.List;

import com.emi.claritry.entities.Carta;
import com.emi.claritry.entities.Resultado;

public class MotorCombate {

    public static final double VIDA_MAXIMA = 20;

    private record Efecto(double dano, double cura) {

    }

    public static Enfrentamiento resolver(Carta mia, Carta suya, double vidaMia, double vidaSuya) {
        double factorMio;
        double factorSuyo;
        String motivo;
        if (mia.getTipo() == suya.getTipo()) {
            factorMio = 0.5;
            factorSuyo = 0.5;
            motivo = "Al ser del mismo tipo, las dos cartas actúan a la mitad";
        } else if (mia.getTipo().vence(suya.getTipo())) {
            factorMio = 1;
            factorSuyo = 0;
            motivo = mia.getTipo().getEtiqueta() + " gana a " + suya.getTipo().getEtiqueta()
                    + " así que solo actúa tu carta";
        } else {
            factorMio = 0;
            factorSuyo = 1;
            motivo = suya.getTipo().getEtiqueta() + " gana a " + mia.getTipo().getEtiqueta()
                    + " así que solo actúa su carta";
        }
        Efecto efMio = efecto(mia, factorMio);
        Efecto efSuyo = efecto(suya, factorSuyo);

        double nuevaMia = vidaMia + efMio.cura();
        double sobranteMio = Math.max(0, nuevaMia - VIDA_MAXIMA);
        nuevaMia = Math.min(nuevaMia, VIDA_MAXIMA);

        double nuevaSuya = vidaSuya + efSuyo.cura();
        double sobranteSuyo = Math.max(0, nuevaSuya - VIDA_MAXIMA);
        nuevaSuya = Math.min(nuevaSuya, VIDA_MAXIMA);

        nuevaSuya = Math.max(0, nuevaSuya - efMio.dano() - sobranteMio);
        nuevaMia = Math.max(0, nuevaMia - efSuyo.dano() - sobranteSuyo);

        String explicacion = motivo + "\n" + describir("Tu carta", mia, efMio, sobranteMio) + "\n" + describir("La del oponente", suya, efSuyo, sobranteSuyo);
        return new Enfrentamiento(mia, suya, nuevaMia, nuevaSuya, explicacion);
    }

    private static Efecto efecto(Carta carta, double factor) {
        double v = carta.getValor() * factor;
        return switch (carta.getTipo()) {
            case TIJERA -> new Efecto(v, 0);
            case PAPEL -> new Efecto(0, v);
            case PIEDRA -> new Efecto(v / 2, v / 2);
        };
    }

    private static String describir(String quien, Carta carta, Efecto e, double sobrante) {
        StringBuilder sb = new StringBuilder(quien + " (" + carta.getNombre() + ")");
        if (e.dano() == 0 && e.cura() == 0) {
            return sb.append(" pierde y no hace efecto").toString();
        }
        if (e.dano() > 0) {
            sb.append(" hace ").append(num(e.dano())).append(" de daño");
        }
        if (e.cura() > 0) {
            sb.append(e.dano() > 0 ? " y" : "").append(" cura ").append(num(e.cura()));
        }
        if (sobrante > 0) {
            sb.append(" (").append(num(sobrante)).append(" de curación sobrante pasa a ser daño)");
        }
        return sb.toString();
    }

    public static String num(double n) {
        return n == Math.floor(n) ? String.valueOf((long) n) : String.valueOf(n);
    }

    public static RondaJugada resolverRonda(int numero, List<Carta> mias, List<Carta> suyas) {
        double vidaMia = VIDA_MAXIMA;
        double vidaSuya = VIDA_MAXIMA;
        List<Enfrentamiento> enfrentamientos = new ArrayList<>();

        for (int i = 0; i < mias.size(); i++) {
            Enfrentamiento e = resolver(mias.get(i), suyas.get(i), vidaMia, vidaSuya);
            enfrentamientos.add(e);
            vidaMia = e.getVidaJugador();
            vidaSuya = e.getVidaRival();
            if (vidaMia <= 0 || vidaSuya <= 0) break;
        }

        Resultado resultado;
        String motivo;
        if (vidaMia <= 0 && vidaSuya <= 0) {
            resultado = Resultado.EMPATE;
            motivo = "Los dos llegáis a 0 a la vez: empate.";
        } else if (vidaSuya <= 0) {
            resultado = Resultado.VICTORIA;
            motivo = "Dejas al enemigo a 0: ganas la ronda.";
        } else if (vidaMia <= 0) {
            resultado = Resultado.DERROTA;
            motivo = "El enemigo te deja a 0: pierdes la ronda.";
        } else if (vidaMia > vidaSuya) {
            resultado = Resultado.VICTORIA;
            motivo = "Nadie llega a 0: ganas por tener más vida (" + num(vidaMia) + " contra " + num(vidaSuya) + ").";
        } else if (vidaMia < vidaSuya) {
            resultado = Resultado.DERROTA;
            motivo = "Nadie llega a 0: pierdes por tener menos vida (" + num(vidaMia) + " contra " + num(vidaSuya) + ").";
        } else {
            resultado = Resultado.EMPATE;
            motivo = "Nadie llega a 0 y tenéis la misma vida: empate.";
        }
        motivo = "\n" + motivo;
        return new RondaJugada(numero, enfrentamientos, resultado, motivo);
    }
}

package com.emi.claritry.game;

import java.util.ArrayList;
import java.util.List;

import com.emi.claritry.entities.Resultado;

import lombok.Getter;
import lombok.Setter;

@Getter
public class EstadoPartida {
    public static final int CARTAS_POR_RONDA = 3;
    private final int numRondas;
    private final String alias;
    private final Jugador jugador;
    private final Jugador rival;
    private final List<RondaJugada> rondas = new ArrayList<>();
    @Setter 
    private boolean guardada;

    public EstadoPartida(String alias, int numRondas, Jugador jugador, Jugador rival){
        this.alias = alias;
        this.numRondas = numRondas;
        this.jugador = jugador;
        this.rival = rival;
    }

    public int getRondaActual() {
        return rondas.size() + 1;
    }
    public boolean isTerminada(){
        return rondas.size() >=numRondas;
    }
    public long getGanadas(){
        return contar(Resultado.VICTORIA);
    }
    public long getPerdidas() { 
        return contar(Resultado.DERROTA); 
    }
    public long getEmpates() { 
        return contar(Resultado.EMPATE); 
    }

    private long contar(Resultado r){
        return rondas.stream().filter(x -> x.getResultado() == r).count();
    }

    public RondaJugada getUltimaRonda(){
        return rondas.isEmpty() ? null : rondas.get(rondas.size() - 1);
    }

    public Resultado getResultadoFinal() {
        if(getGanadas() > getPerdidas()){
            return Resultado.VICTORIA;
        }
        if(getGanadas() < getPerdidas()){
            return Resultado.DERROTA;
        }
        return Resultado.EMPATE;
    }

    public void registrarRonda(RondaJugada ronda) {
        rondas.add(ronda);
    }
    
    public String claseRonda(int numero) {
        if (numero == getRondaActual() && !isTerminada()) return "ronda-actual";
        if (numero > rondas.size()) return "";
        return switch (rondas.get(numero - 1).getResultado()) {
            case VICTORIA -> "ronda-ganada";
            case DERROTA -> "ronda-perdida";
            case EMPATE -> "ronda-empate";
        };
    }

    public String getClaseResultado() {
        return switch (getResultadoFinal()) {
            case VICTORIA -> "resultado-victoria";
            case DERROTA -> "resultado-derrota";
            case EMPATE -> "resultado-empate";
        };
    }
}

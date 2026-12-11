package com.emi.claritry.game;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import com.emi.claritry.entities.Carta;

import lombok.Getter;

@Getter 
public class Jugador {

    private final String nombreMazo;
    private final List<Carta> mazo = new ArrayList<>();
    private final List<Carta> mano = new ArrayList<>();
    private final List<Carta> descartes = new ArrayList<>();

    public Jugador(String nombreMazo, Collection<Carta> cartas){
        this.nombreMazo = nombreMazo;
        mazo.addAll(cartas);
        Collections.shuffle(mazo);
    }

    public void robarHasta(int n){
        while(mano.size() < n){
            if(mazo.isEmpty()) {
                if (descartes.isEmpty()){
                    return;
                }
                mazo.addAll(descartes);
                descartes.clear();
                Collections.shuffle(mazo);
            }
            mano.add(mazo.remove(0));
        }
    }

    public Carta buscarEnMano(Long id){
        return mano.stream().filter(c -> c.getId().equals(id)).findFirst().orElse(null);
    }

    public void descartarMano(){
        descartes.addAll(mano);
        mano.clear();
    }
}

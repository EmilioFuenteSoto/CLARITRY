package com.emi.claritry.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.emi.claritry.entities.PartidaJugada;

public interface PartidaJugadaRepository extends JpaRepository<PartidaJugada, Long> {


    List<PartidaJugada> findAllByOrderByFechaDesc();


    List<PartidaJugada> findByNumRondasOrderByFechaDesc(int numRondas);
}

package com.emi.claritry.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.emi.claritry.entities.Carta;
import com.emi.claritry.entities.Tipo;


public interface CartaRepository extends JpaRepository<Carta, Long> {


    List<Carta> findAllByOrderByNombreAsc();

    List<Carta> findByTipoOrderByNombreAsc(Tipo tipo);


    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}

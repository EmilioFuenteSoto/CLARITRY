package com.emi.claritry.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class PartidaJugada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false, length = 40)
    private String alias;

    @Column(nullable = false, length = 60)
    private String nombreMazoJugador;

    @Column(nullable = false, length = 60)
    private String nombreMazoRival;

    @Column(nullable = false)
    private int numRondas;        

    private int rondasGanadas;
    private int rondasPerdidas;
    private int empates;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Resultado resultado;
}

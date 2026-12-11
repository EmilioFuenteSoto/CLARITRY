package com.emi.claritry.entities;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Data
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Mazo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 20)
    private String codigo;

    @EqualsAndHashCode.Include
    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(nullable = false)
    private boolean predefinido;

    private LocalDate fecha;

    @ManyToMany
    @JoinTable(name = "mazo_carta",
            joinColumns = @JoinColumn(name = "mazo_id"),
            inverseJoinColumns = @JoinColumn(name = "carta_id"),
            uniqueConstraints = @UniqueConstraint(columnNames = { "mazo_id", "carta_id" }))
    @OrderBy("tipo, nombre")
    @ToString.Exclude
    private Set<Carta> cartas = new HashSet<>();

    public int getCosteTotal() {
        return cartas.stream().mapToInt(Carta::getCoste).sum();
    }

    public long contarTipo(Tipo tipo){
        return cartas.stream().filter(c -> c.getTipo() == tipo).count();
    }
}

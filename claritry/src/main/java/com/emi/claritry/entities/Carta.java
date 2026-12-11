package com.emi.claritry.entities;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Data
@NoArgsConstructor

@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Carta {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(unique = true, length = 10)
    private String codigo;

    @EqualsAndHashCode.Include
    @Column(nullable = false, unique = true, length = 60)
    private String nombre;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Tipo tipo;


    @Column(nullable = false)
    private Integer valor;


    private String imagen;

    @ManyToMany(mappedBy = "cartas")
    @ToString.Exclude
    private Set<Mazo> mazos = new HashSet<>();


    public int getCoste() {
        return valor == null ? 0 : valor * 2;
    }

    public String getImagenMostrar() {
        if (imagen != null && !imagen.isBlank()) {
            return imagen;
        }
        return tipo != null ? tipo.getImagenDefecto() : null;
    }
}

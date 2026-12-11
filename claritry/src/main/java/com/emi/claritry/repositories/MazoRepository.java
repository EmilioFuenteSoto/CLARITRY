package com.emi.claritry.repositories;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.emi.claritry.entities.Mazo;

public interface MazoRepository extends JpaRepository<Mazo, Long> {

    // Tus mazos / los del ordenador.
    // @EntityGraph: trae las cartas EN LA MISMA consulta (join). Sin él, al pintar el coste de cada
    // mazo se lanzaría una consulta extra por mazo (problema N+1) o, con open-in-view=false,
    // una LazyInitializationException.
    @EntityGraph(attributePaths = "cartas")
    List<Mazo> findByPredefinidoFalseOrderByNombreAsc();

    @EntityGraph(attributePaths = "cartas")
    List<Mazo> findByPredefinidoTrueOrderByNombreAsc();

    // ¿Hay algún mazo cuyo atributo "cartas" contenga una carta con este id?
    // Spring recorre la N:M por ti: join mazo -> mazo_carta -> carta.
    boolean existsByCartasId(Long cartaId);

    // Un mazo con sus cartas ya cargadas (para el detalle y la edición).
    // JPQL: se escribe sobre ENTIDADES y ATRIBUTOS (Mazo, m.cartas), no sobre tablas.
    @Query("select m from Mazo m left join fetch m.cartas where m.id = :id")
    Optional<Mazo> buscarConCartas(@Param("id") Long id);

    // Ids de todas las cartas que están en al menos un mazo, en UNA sola consulta.
    // El catálogo lo usa para decidir si muestra "Editar/Eliminar" o el candado.
    @Query("select distinct c.id from Mazo m join m.cartas c")
    Set<Long> idsCartasEnUso();
}

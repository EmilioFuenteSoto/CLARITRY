package com.emi.claritry.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.emi.claritry.dto.NuevaPartidaForm;
import com.emi.claritry.entities.Carta;
import com.emi.claritry.entities.Mazo;
import com.emi.claritry.entities.PartidaJugada;
import com.emi.claritry.exceptions.OperacionNoPermitidaException;
import com.emi.claritry.game.EstadoPartida;
import com.emi.claritry.game.Jugador;
import com.emi.claritry.game.MotorCombate;
import com.emi.claritry.game.RondaJugada;
import com.emi.claritry.repositories.PartidaJugadaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PartidaService {

    private static final List<Integer> RONDAS_VALIDAS = List.of(3, 5, 7);
    private final Random azar = new Random();

    private final MazoService mazoService;
    private final PartidaJugadaRepository partidaRepo;

    public EstadoPartida iniciar(NuevaPartidaForm form) {
        if (!RONDAS_VALIDAS.contains(form.getNumRondas())) {
            throw new OperacionNoPermitidaException("La partida debe ser de 3, 5 o 7 rondas.");
        }
        Mazo mio = mazoService.obtener(form.getMazoId());
        if (mio.isPredefinido()) {
            throw new OperacionNoPermitidaException("Tienes que jugar con uno de tus mazos.");
        }
        List<Long> ids = mio.getCartas().stream().map(Carta::getId).toList();
        if (!mazoService.validar(ids).isEmpty()) {
            throw new OperacionNoPermitidaException("Ese mazo no es válido.");
        }

        List<Mazo> delOrdenador = mazoService.listarDelOrdenador();
        Mazo rival = delOrdenador.get(azar.nextInt(delOrdenador.size()));

        EstadoPartida estado = new EstadoPartida(form.getAlias().trim(), form.getNumRondas(),
                new Jugador(mio.getNombre(), mio.getCartas()),
                new Jugador(rival.getNombre(), rival.getCartas()));
        estado.getJugador().robarHasta(EstadoPartida.CARTAS_POR_RONDA);
        estado.getRival().robarHasta(EstadoPartida.CARTAS_POR_RONDA);
        return estado;
    }

    @Transactional
    public void jugar(EstadoPartida estado, int ronda, List<Long> orden) {
        if (estado.isTerminada()) {
            throw new OperacionNoPermitidaException("La partida ya ha terminado.");
        }
        if (ronda != estado.getRondaActual()) {
            throw new OperacionNoPermitidaException("Esa ronda ya se ha jugado.");
        }
        List<Carta> mano = estado.getJugador().getMano();
        if (orden == null || orden.size() != mano.size() || new HashSet<>(orden).size() != mano.size()) {
            throw new OperacionNoPermitidaException("Coloca tus 3 cartas, cada una en una posición distinta.");
        }
        List<Carta> mias = new ArrayList<>();
        for (Long id : orden) {
            Carta carta = estado.getJugador().buscarEnMano(id);
            if (carta == null) {
                throw new OperacionNoPermitidaException("Esa carta no está en tu mano.");
            }
            mias.add(carta);
        }

        RondaJugada resultado = MotorCombate.resolverRonda(ronda, mias, new ArrayList<>(estado.getRival().getMano()));
        estado.registrarRonda(resultado);

        estado.getJugador().descartarMano();
        estado.getRival().descartarMano();
        if (!estado.isTerminada()) {
            estado.getJugador().robarHasta(EstadoPartida.CARTAS_POR_RONDA);
            estado.getRival().robarHasta(EstadoPartida.CARTAS_POR_RONDA);
        }

        if (estado.isTerminada()) {
            registrar(estado);
        }
    }

    private void registrar(EstadoPartida estado) {
        if (estado.isGuardada())
            return;
        PartidaJugada partida = new PartidaJugada();
        partida.setFecha(LocalDateTime.now());
        partida.setAlias(estado.getAlias());
        partida.setNombreMazoJugador(estado.getJugador().getNombreMazo());
        partida.setNombreMazoRival(estado.getRival().getNombreMazo());
        partida.setNumRondas(estado.getNumRondas());
        partida.setRondasGanadas((int) estado.getGanadas());
        partida.setRondasPerdidas((int) estado.getPerdidas());
        partida.setEmpates((int) estado.getEmpates());
        partida.setResultado(estado.getResultadoFinal());
        partidaRepo.save(partida);
        estado.setGuardada(true);
    }

    public List<PartidaJugada> historial(Integer rondas) {
        return rondas == null ? partidaRepo.findAllByOrderByFechaDesc() : partidaRepo.findByNumRondasOrderByFechaDesc(rondas);
    }
}

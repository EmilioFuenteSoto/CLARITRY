package com.emi.claritry.services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.emi.claritry.dto.MazoForm;
import com.emi.claritry.entities.Carta;
import com.emi.claritry.entities.Mazo;
import com.emi.claritry.entities.Tipo;
import com.emi.claritry.exceptions.OperacionNoPermitidaException;
import com.emi.claritry.exceptions.RecursoNoEncontradoException;
import com.emi.claritry.repositories.CartaRepository;
import com.emi.claritry.repositories.MazoRepository;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
@Transactional(readOnly = true)
public class MazoService {
    public static final int CARTAS_POR_MAZO = 8;
    public static final int COSTE_MAXIMO = 100;
    public static final int MINIMO_POR_TIPO = 2;

    private final MazoRepository mazoRepo;
    private final CartaRepository cartaRepo;

    public List<Mazo> listarPropios(){
        return mazoRepo.findByPredefinidoFalseOrderByNombreAsc();
    }

    public List<Mazo> listarDelOrdenador(){
        return mazoRepo.findByPredefinidoTrueOrderByNombreAsc();
    }

    public List<Carta> cartasDisponibles(){
        return cartaRepo.findAll(Sort.by("tipo", "nombre"));
    }

    public Mazo obtener(Long id){
        return mazoRepo.buscarConCartas(id).orElseThrow(() -> new RecursoNoEncontradoException("No existe el mazo con id: " + id));
    }

    public List<String> validar (List<Long> cartasIds){
        List<String> errores = new ArrayList<>();
        Set<Long> distintos = new HashSet<>(cartasIds == null ? List.of() : cartasIds);
        List<Carta> cartas = cartaRepo.findAllById(distintos);

        if(cartas.size() != CARTAS_POR_MAZO) {
            errores.add("Debes elegir exactamente " + CARTAS_POR_MAZO + " cartas distintas, tan solo elegiste " + cartas.size());
        }
        int coste = cartas.stream().mapToInt(Carta::getCoste).sum();
        if(coste > COSTE_MAXIMO){
            errores.add("El coste total es de " + coste + " y el máximo permitido es " + COSTE_MAXIMO);
        }
        for (Tipo tipo : Tipo.values()){
            long n = cartas.stream().filter(c -> c.getTipo() == tipo).count();
            if(n < MINIMO_POR_TIPO){
                errores.add("Necesitas al menos " + MINIMO_POR_TIPO + " cartas de " + tipo.getEtiqueta() + " y actualmente tienes solo " + n);
            }
        }
        return errores;
    }

    @Transactional 
    public Mazo crear(MazoForm form){
        comprobarValido(form);
        Mazo mazo = new Mazo();
        mazo.setNombre(form.getNombre().trim());
        mazo.setPredefinido(false);
        mazo.setCartas(new HashSet<>(cartaRepo.findAllById(form.getCartasIds())));
        mazo.setFecha(LocalDate.now());
        return mazoRepo.save(mazo);
    }

    @Transactional 
    public Mazo duplicar(long id){
        Mazo mazoOg = obtener(id);
        Mazo mazo = new Mazo();
        mazo.setNombre("Copia de " + mazoOg.getNombre().trim());
        mazo.setPredefinido(false);
        Set<Carta> cartasCopy = new HashSet<>(mazo.getCartas());
        mazo.setCartas(cartasCopy);
        mazo.setFecha(LocalDate.now());
        return mazoRepo.save(mazo);
    }

    @Transactional 
    public Mazo editar(Long id, MazoForm form){

        Mazo mazo = obtener(id);
        comprobarQueEsPropio(mazo);
        comprobarValido(form);
        mazo.setNombre(form.getNombre().trim());
        mazo.getCartas().clear();
        mazo.getCartas().addAll(cartaRepo.findAllById(form.getCartasIds()));
        return mazoRepo.save(mazo);
    }

    @Transactional 
    public void borrar(Long id){
        Mazo mazo = obtener(id);
        comprobarQueEsPropio(mazo);
        mazoRepo.delete(mazo);
    }

    public MazoForm formDesde(Mazo mazo){
        MazoForm form = new MazoForm();
        form.setNombre(mazo.getNombre());
        form.setCartasIds(new ArrayList<>(mazo.getCartas().stream().map(Carta::getId).toList()));
        return form;
    }

    private void comprobarQueEsPropio(Mazo mazo){
        if(mazo.isPredefinido()){
            throw new OperacionNoPermitidaException("Los mazos predefinidos no pueden ser modificados ni eliminados, Sorry 😢");
        }
    }

    private void comprobarValido(MazoForm form) {
        List <String> errores = validar(form.getCartasIds());
        if(!errores.isEmpty()){
            throw new OperacionNoPermitidaException(String.join(" ", errores));
        }
    }

}

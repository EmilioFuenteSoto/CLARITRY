package com.emi.claritry.services;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.emi.claritry.dto.CartaForm;
import com.emi.claritry.entities.Carta;
import com.emi.claritry.entities.Tipo;
import com.emi.claritry.exceptions.OperacionNoPermitidaException;
import com.emi.claritry.exceptions.RecursoNoEncontradoException;
import com.emi.claritry.repositories.CartaRepository;
import com.emi.claritry.repositories.MazoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor           
@Transactional(readOnly = true)    
public class CartaService {

    private final CartaRepository cartaRepo;
    private final MazoRepository mazoRepo;
    private final ImagenService imagenService;

    public List<Carta> listar(Tipo tipo) {
        return tipo == null
                ? cartaRepo.findAllByOrderByNombreAsc()
                : cartaRepo.findByTipoOrderByNombreAsc(tipo);
    }

    public long contarTodas() {
        return cartaRepo.count();
    }

    public Set<Long> idsEnUso() {
        return mazoRepo.idsCartasEnUso();
    }

    public boolean existeNombre(String nombre) {
        return cartaRepo.existsByNombreIgnoreCase(nombre);
    }


    @Transactional
    public Carta crear(CartaForm form) {
        Carta carta = new Carta();
        carta.setNombre(form.getNombre().trim());
        carta.setTipo(form.getTipo());
        carta.setValor(form.getValor());
        if(form.getImagenArchivo() != null && !form.getImagenArchivo().isEmpty()){
            carta.setImagen(imagenService.guardar(form.getImagenArchivo()));
        }
        return cartaRepo.save(carta);
    }

    @Transactional 
    public Carta editar(Long id, CartaForm form){
        comprobarQueNoEstaEnUso(id);
        Carta carta = obtener (id);
        carta.setNombre(form.getNombre().trim());
        carta.setTipo(form.getTipo());
        carta.setValor(form.getValor());
        if(form.getImagenArchivo() != null && !form.getImagenArchivo().isEmpty()){
            carta.setImagen(imagenService.guardar(form.getImagenArchivo()));
        }
        return cartaRepo.save(carta);
    }

    public CartaForm formDesde(Carta carta){
        CartaForm form = new CartaForm();
        form.setNombre(carta.getNombre());
        form.setTipo(carta.getTipo());
        form.setValor(carta.getValor());
        return form;
    }

    @Transactional 
    public void borrar(Long id){
        comprobarQueNoEstaEnUso(id);
        cartaRepo.delete(obtener(id));
    }

    private void comprobarQueNoEstaEnUso(Long id){
        if (mazoRepo.existsByCartasId(id)){
            throw new OperacionNoPermitidaException("La carta ya está en un mazo y no se puede modificar ni eliminar. Eliminala de los mazos antes de hacer esta operación");
        }
    }

    public boolean existeOtraConNombre(String nombre, Long id){
        return cartaRepo.existsByNombreIgnoreCaseAndIdNot(nombre, id);
    }

    public boolean estaEnUso(Long id){
        return mazoRepo.existsByCartasId(id);
    }

    public Carta obtener(Long id){
        return cartaRepo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("No existe la carta con id " + id));
    }
}

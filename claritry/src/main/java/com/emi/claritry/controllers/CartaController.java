package com.emi.claritry.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.emi.claritry.dto.CartaForm;
import com.emi.claritry.entities.Carta;
import com.emi.claritry.entities.Tipo;
import com.emi.claritry.services.CartaService;
import com.emi.claritry.services.ImagenService;

import org.springframework.web.bind.annotation.PathVariable;
import com.emi.claritry.exceptions.OperacionNoPermitidaException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestBody;


@Controller
@RequiredArgsConstructor
@RequestMapping("/cartas")
public class CartaController {

    private final CartaService cartaService;
    private final ImagenService imagenService;

    @GetMapping
    public String listar(@RequestParam(required = false) Tipo tipo, Model model) {
        model.addAttribute("cartas", cartaService.listar(tipo));
        model.addAttribute("total", cartaService.contarTodas());
        model.addAttribute("enUso", cartaService.idsEnUso());
        model.addAttribute("tipos", Tipo.values());
        model.addAttribute("tipoActual", tipo);
        return "cartas";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("carta", new CartaForm());
        model.addAttribute("tipos", Tipo.values());
        return "formulario-carta";
    }

    // POST /cartas -> recibe el formulario
    // @Valid lanza las validaciones de CartaForm; los errores quedan en BindingResult
    // (que DEBE ir justo después del objeto validado).
    @PostMapping
    public String guardar(@Valid @ModelAttribute("carta") CartaForm form,
                          BindingResult result,
                          Model model,
                          RedirectAttributes flash) {

        // Validación que necesita la base de datos: no la puede hacer una anotación.
        if (!result.hasFieldErrors("nombre") && cartaService.existeNombre(form.getNombre().trim())) {
            result.rejectValue("nombre", "duplicado", "Ya existe una carta con ese nombre");
        }

        String errorImagen = imagenService.validar(form.getImagenArchivo());
        if(errorImagen !=null){
            result.rejectValue("imagenArchivo", "imagen", errorImagen);
        }

        if (result.hasErrors()) {
            // Se vuelve a pintar el MISMO formulario: "carta" sigue en el modelo con lo que escribió
            // el usuario, y los errores van con él. Lo que no viene del formulario hay que recargarlo.
            model.addAttribute("tipos", Tipo.values());
            return "formulario-carta";
        }

        Carta creada = cartaService.crear(form);
        // Patrón POST-redirect-GET: tras guardar, se redirige. Si el usuario pulsa F5 no se reenvía el POST.
        // El atributo flash sobrevive a la redirección (una sola vez).
        flash.addFlashAttribute("mensaje", creada.getNombre() + " ha sidos creada");
        return "redirect:/cartas";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        if(cartaService.estaEnUso(id)){
            flash.addFlashAttribute("error", "Esta carta está en un mazo y no puede ser editada");
            return "redirect:/cartas";
        }
        model.addAttribute("carta", cartaService.formDesde(cartaService.obtener(id)));
        model.addAttribute("cartaId", id);
        model.addAttribute("tipos", Tipo.values());
        return "formulario-carta";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("carta") CartaForm form, BindingResult result, Model model, RedirectAttributes flash) {
        if(!result.hasFieldErrors("nombre") && cartaService.existeOtraConNombre(form.getNombre().trim(), id)){
            result.rejectValue("nombre", "duplicado", "Ya existe una carta con ese nombre");
        }
        String errorImagen = imagenService.validar(form.getImagenArchivo());
        if(errorImagen !=null){
            result.rejectValue("imagenArchivo", "imagen", errorImagen);
        }
        if(result.hasErrors()){
            model.addAttribute("cartaId", id);
            model.addAttribute("tipos", Tipo.values());
            return "formulario-carta";
        }
        try{
            Carta carta = cartaService.editar(id, form);
            flash.addFlashAttribute("mensaje", "Carta " + carta.getNombre() + " actualizada");
        } catch (OperacionNoPermitidaException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/cartas";
    }

    @PostMapping("/{id}/borrar")
    public String borrar(@PathVariable Long id, RedirectAttributes flash){
        try{
            cartaService.borrar(id);
            flash.addFlashAttribute("mensaje", "Carta eliminada");
        } catch (OperacionNoPermitidaException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cartas";
    }
    
}

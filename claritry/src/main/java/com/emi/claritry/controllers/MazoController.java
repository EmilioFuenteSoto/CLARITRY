package com.emi.claritry.controllers;

import javax.naming.Binding;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;

import com.emi.claritry.dto.MazoForm;
import com.emi.claritry.entities.Mazo;
import com.emi.claritry.entities.Tipo;
import com.emi.claritry.exceptions.OperacionNoPermitidaException;
import com.emi.claritry.services.MazoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Controller
@RequiredArgsConstructor
@RequestMapping("/mazos")
public class MazoController {
    private final MazoService mazoService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("propios", mazoService.listarPropios());
        model.addAttribute("delOrdenador", mazoService.listarDelOrdenador());
        model.addAttribute("tipos", Tipo.values());
        return "mazos";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("mazo", new MazoForm());
        cargarDatosFormulario(model);
        return "formulario-mazo";
    }

    @PostMapping
    public String guardar(@Valid @ModelAttribute("mazo") MazoForm form, BindingResult result, Model model,
            RedirectAttributes flash) {
        mazoService.validar(form.getCartasIds()).forEach(e -> result.reject("mazo", e));
        if (result.hasErrors()) {
            cargarDatosFormulario(model);
            return "formulario-mazo";
        }
        Mazo mazo = mazoService.crear(form);
        flash.addFlashAttribute("mensaje", "Mazo " + mazo.getNombre() + " creado con éxito. Grande loquete 👌");
        return "redirect:/mazos";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        Mazo mazo = mazoService.obtener(id);
        if (mazo.isPredefinido()) {
            flash.addAttribute("error", "Los mazos predefinidos no pueden ser editados");
            return "redirect:/mazos";
        }
        model.addAttribute("mazo", mazoService.formDesde(mazo));
        model.addAttribute("mazoId", id);
        cargarDatosFormulario(model);
        return "/mazo";
    }

    @PostMapping("/{id}/duplicar")
    public String duplicar(@PathVariable Long id, RedirectAttributes flash) {

        mazoService.duplicar(id);
        flash.addFlashAttribute("mensaje", "Mazo eliminado");

        return "redirect:/mazos";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("mazo") MazoForm form, BindingResult result,
            Model model, RedirectAttributes flash) {
        mazoService.validar(form.getCartasIds()).forEach(e -> result.reject("mazo", e));
        if (result.hasErrors()) {
            model.addAttribute("mazoId", id);
            cargarDatosFormulario(model);
            return "formulario-mazo";
        }
        try {
            mazoService.editar(id, form);
            flash.addFlashAttribute("mensaje", "El mazo ha sido actualizado");
        } catch (OperacionNoPermitidaException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/mazos";
    }

    @PostMapping("/{id}/borrar")
    public String borrar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            mazoService.borrar(id);
            flash.addFlashAttribute("mensaje", "Mazo eliminado");
        } catch (OperacionNoPermitidaException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/mazos";
    }

    private void cargarDatosFormulario(Model model) {
        model.addAttribute("cartas", mazoService.cartasDisponibles());
        model.addAttribute("tipos", Tipo.values());
    }

}

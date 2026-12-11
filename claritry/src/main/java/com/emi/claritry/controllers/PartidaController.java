package com.emi.claritry.controllers;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.emi.claritry.dto.NuevaPartidaForm;
import com.emi.claritry.exceptions.OperacionNoPermitidaException;
import com.emi.claritry.exceptions.RecursoNoEncontradoException;
import com.emi.claritry.game.EstadoPartida;
import com.emi.claritry.services.MazoService;
import com.emi.claritry.services.PartidaService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/partida")
public class PartidaController {

    private static final String SESION = "partida";      // clave en la sesión

    private final PartidaService partidaService;
    private final MazoService mazoService;

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("form", new NuevaPartidaForm());
        model.addAttribute("mazos", mazoService.listarPropios());
        return "nueva-partida";
    }

    @PostMapping
    public String empezar(@Valid @ModelAttribute("form") NuevaPartidaForm form, BindingResult result,
                          Model model, HttpSession session) {
        if (!result.hasErrors()) {
            try {
                session.setAttribute(SESION, partidaService.iniciar(form));
                return "redirect:/partida";
            } catch (OperacionNoPermitidaException | RecursoNoEncontradoException e) {
                result.reject("partida", e.getMessage());
            }
        }
        model.addAttribute("mazos", mazoService.listarPropios());
        return "nueva-partida";
    }

    @GetMapping
    public String combate(HttpSession session, Model model) {
        EstadoPartida estado = (EstadoPartida) session.getAttribute(SESION);
        if (estado == null) return "redirect:/partida/nueva";
        if (estado.isTerminada()) return "redirect:/partida/resultado";
        model.addAttribute("p", estado);
        return "combate";
    }

    @PostMapping("/jugar")
    public String jugar(@RequestParam int ronda, @RequestParam(required = false) List<Long> orden,
                        HttpSession session, RedirectAttributes flash) {
        EstadoPartida estado = (EstadoPartida) session.getAttribute(SESION);
        if (estado == null) return "redirect:/partida/nueva";
        try {
            partidaService.jugar(estado, ronda, orden);
        } catch (OperacionNoPermitidaException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return estado.isTerminada() ? "redirect:/partida/resultado" : "redirect:/partida#zona-juego";
    }

    @PostMapping("/abandonar")
    public String abandonar(HttpSession session, RedirectAttributes flash) {
        session.removeAttribute(SESION);          // no se guarda en ningún sitio
        flash.addFlashAttribute("mensaje", "Partida abandonada: no aparecerá en el historial.");
        return "redirect:/partida/nueva";
    }

    @GetMapping("/resultado")
    public String resultado(HttpSession session, Model model) {
        EstadoPartida estado = (EstadoPartida) session.getAttribute(SESION);
        if (estado == null || !estado.isTerminada()) return "redirect:/partida";
        model.addAttribute("p", estado);
        return "resultado";
    }
}
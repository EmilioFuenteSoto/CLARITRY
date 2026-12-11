package com.emi.claritry.controllers;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.emi.claritry.services.PartidaService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class HistorialController {

    private final PartidaService partidaService;

    @GetMapping("/historial")
    public String historial(@RequestParam(required = false) Integer rondas, Model model) {
        if (rondas != null && !List.of(3, 5, 7).contains(rondas)) {
            rondas = null;
        }
        model.addAttribute("partidas", partidaService.historial(rondas));
        model.addAttribute("rondas", rondas);
        return "historial";
    }
}
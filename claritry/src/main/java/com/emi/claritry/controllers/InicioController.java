package com.emi.claritry.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    @GetMapping("/")
    public String inicio() {
        return "inicio";
    }

    // Página de reglas: obligatoria y enlazada desde el inicio
    @GetMapping("/reglas")
    public String reglas() {
        return "reglas";
    }
}

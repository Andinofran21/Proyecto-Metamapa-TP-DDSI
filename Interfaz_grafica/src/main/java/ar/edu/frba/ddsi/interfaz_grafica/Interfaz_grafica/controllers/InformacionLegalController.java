package ar.edu.frba.ddsi.interfaz_grafica.Interfaz_grafica.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InformacionLegalController {

    @GetMapping("/informacion-legal")
    public String mostrarInformacionLegal(Model model) {
        model.addAttribute("titulo", "Información Legal");
        model.addAttribute("contenido", "informacion-legal");
        return "informacion-legal";
    }
}
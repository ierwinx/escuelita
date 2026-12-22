package com.ierwinx.escuelita.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ierwinx.escuelita.services.CorreoService;

import jakarta.mail.MessagingException;

@Controller
@RequestMapping("/email")
public class CorreoController {

    private final CorreoService correoService;

    public CorreoController(CorreoService correoService) {
        this.correoService = correoService;
    }

    // Envía el correo y muestra en el navegador la misma plantilla
    @GetMapping("/felicitar")
    public String felicitar(Model model) {
        String nombre = "Erwin";
        try {
            correoService.felicitar(nombre);
            model.addAttribute("exito", true);
            return "correos/envio";
        } catch (MessagingException e) {
            model.addAttribute("exito", false);
            return "correos/envio";
        }

    }

}

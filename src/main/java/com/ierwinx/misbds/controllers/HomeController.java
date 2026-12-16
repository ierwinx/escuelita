package com.ierwinx.misbds.controllers;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.ierwinx.misbds.entities.Alumno;
import com.ierwinx.misbds.services.AlumnoService;


@Controller
public class HomeController {

    private final AlumnoService alumnoService;

    public HomeController(AlumnoService alumnoService) {
        this.alumnoService = alumnoService;
    }
    
    @GetMapping("/")
    public String home(Model model) {

        List<Alumno> alumnos = alumnoService.getAllAlumnos();
        List<Alumno> alunmoEspecificos = alumnoService.obtenerPorGurpoA();

        model.addAttribute("saludo", "Escuelita");
        model.addAttribute("alumnos", alumnos);
        model.addAttribute("grupos", alunmoEspecificos);
        model.addAttribute("contador", alumnoService.contadorAlumnos());
        return "home";
    }
    

}

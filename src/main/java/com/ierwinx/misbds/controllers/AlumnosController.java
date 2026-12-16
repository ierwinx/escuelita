package com.ierwinx.misbds.controllers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ierwinx.misbds.entities.Alumno;
import com.ierwinx.misbds.models.AlumnoModel;
import com.ierwinx.misbds.services.AlumnoService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
@RequestMapping("/alumnos")
public class AlumnosController {

    private final AlumnoService alumnoService;

    public AlumnosController(AlumnoService alumnoService) {
        this.alumnoService = alumnoService;
    }
    
    @GetMapping("/")
    public String home(Model model, @PageableDefault(size = 10, sort = "id") Pageable paginacion) {
        Page<Alumno> alumnos = alumnoService.getAllAlumnosPaginado(paginacion);
        model.addAttribute("alumno", AlumnoModel.vacio());
        model.addAttribute("alumnos", alumnos);
        model.addAttribute("proyecto", "Escuelita del pueblito");
        return "alumnos";
    }

    @GetMapping("/agregar")
    public String crear(Model model) {
        model.addAttribute("alumno", AlumnoModel.vacio());
        model.addAttribute("proyecto", "Escuelita del pueblito");
        return "agregaalumno";
    }

    @PostMapping("/agregar")
    public String guardar(
        Model model,
        @Valid @ModelAttribute("alumno") AlumnoModel alumno,
        BindingResult result
    ) {
        if (result.hasErrors()) {
            model.addAttribute("proyecto", "Escuelita del pueblito");
            return "agregaalumno";
        }
        alumnoService.guardar(alumno);
        return "redirect:/alumnos/";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(Model model, @PathVariable Long id) {
        alumnoService.eliminar(id);
        return "redirect:/alumnos/";
    }

}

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

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;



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
        int paginasVisibles = 10;
        int paginaInicio = Math.max(0, Math.min(alumnos.getNumber() - paginasVisibles / 2, alumnos.getTotalPages() - paginasVisibles));
        int paginaFin = Math.min(paginaInicio + paginasVisibles - 1, alumnos.getTotalPages() - 1);
        model.addAttribute("alumno", AlumnoModel.vacio());
        model.addAttribute("alumnos", alumnos);
        model.addAttribute("paginaInicio", paginaInicio);
        model.addAttribute("paginaFin", paginaFin);
        model.addAttribute("proyecto", "Escuelita del pueblito");
        return "alumnos";
    }

    @GetMapping("/agregar")
    public String crear(Model model) {
        model.addAttribute("alumno", AlumnoModel.vacio());
        model.addAttribute("proyecto", "Escuelita del pueblito");
        model.addAttribute("modoEdicion", false);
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
            model.addAttribute("modoEdicion", false);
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

    @GetMapping("/editar/{id}")
    public String editar(Model model, @PathVariable Long id) {
        Alumno alumnoEncontrado = alumnoService.obtenerporID(id);
        AlumnoModel alumno = new AlumnoModel(
            alumnoEncontrado.getNombre(),
            alumnoEncontrado.getApellidos(),
            alumnoEncontrado.getFechaNacimiento(),
            alumnoEncontrado.getMatricula(),
            alumnoEncontrado.getGrado(),
            alumnoEncontrado.getGrupo()
        );
        model.addAttribute("alumno", alumno);
        model.addAttribute("alumnoId", id);
        model.addAttribute("modoEdicion", true);
        model.addAttribute("proyecto", "Escuelita del pueblito");
        return "agregaalumno";
    }

    @PostMapping("/editar/{id}")
    public String actualizar(
        @PathVariable Long id,
        Model model,
        @Valid @ModelAttribute("alumno") AlumnoModel alumno,
        BindingResult result
    ) {
        if (result.hasErrors()) {
            model.addAttribute("alumnoId", id);
            model.addAttribute("modoEdicion", true);
            model.addAttribute("proyecto", "Escuelita del pueblito");
            return "agregaalumno";
        }
        alumnoService.actualizar(alumno, id);
        return "redirect:/alumnos/";
    }
    

}

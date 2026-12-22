package com.ierwinx.escuelita.controllers;

import java.nio.charset.StandardCharsets;
import java.util.Set;

import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ierwinx.escuelita.entities.Alumno;
import com.ierwinx.escuelita.models.AlumnoModel;
import com.ierwinx.escuelita.services.AlumnoService;
import com.ierwinx.escuelita.services.DownloadFilesService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequestMapping("/alumnos")
public class AlumnosController {

    private final AlumnoService alumnoService;
    private final DownloadFilesService downloadFilesService;

    public AlumnosController(AlumnoService alumnoService, DownloadFilesService downloadFilesService) {
        this.alumnoService = alumnoService;
        this.downloadFilesService = downloadFilesService;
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
        return "alumnos";
    }

    @GetMapping("/agregar")
    public String crear(Model model) {
        model.addAttribute("alumno", AlumnoModel.vacio());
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
        AlumnoModel alumno = alumnoService.obtenerporID(id);
        model.addAttribute("alumno", alumno);
        model.addAttribute("alumnoId", id);
        model.addAttribute("modoEdicion", true);
        model.addAttribute("tieneFoto", alumnoService.obtenerFoto(id).isPresent());
        return "agregaalumno";
    }

    @GetMapping("/foto/{id}")
    public ResponseEntity<Resource> foto(@PathVariable Long id) {

        Set<MediaType> TIPOS_FOTO = Set.of(MediaType.IMAGE_JPEG, MediaType.IMAGE_PNG, MediaType.parseMediaType("image/webp"));

        Resource foto = alumnoService.obtenerFoto(id).orElse(null);
        MediaType tipo = MediaTypeFactory.getMediaType(foto).orElse(null);
        if (foto == null || tipo == null || !TIPOS_FOTO.contains(tipo)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().contentType(tipo).body(foto);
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
            model.addAttribute("tieneFoto", alumnoService.obtenerFoto(id).isPresent());
            return "agregaalumno";
        }
        alumnoService.actualizar(alumno, id);
        return "redirect:/alumnos/";
    }
    
    @GetMapping("/exportar/csv")
    public ResponseEntity<byte[]> exportar() {
        String csv = downloadFilesService.csv();

        byte[] contenido = ("\uFEFF" + csv).getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=alumnos.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .contentLength(contenido.length)
                .body(contenido);
    }

    @GetMapping("/exportar/pdf")
    public ResponseEntity<byte[]> exportarpdf() {
        byte[] pdf = downloadFilesService.generarPdf();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=alumnos.pdf")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .contentLength(pdf.length)
                .body(pdf);
    }
    @GetMapping("/ver/pdf")
    public ResponseEntity<byte[]> verPdfArchivo() {
        byte[] pdf = downloadFilesService.generarPdf();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=alumnos.pdf")   // inline = mostrar, attachment = descargar
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdf.length)
                .body(pdf);
    }

}

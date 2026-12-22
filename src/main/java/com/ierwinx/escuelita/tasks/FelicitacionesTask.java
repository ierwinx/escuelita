package com.ierwinx.escuelita.tasks;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.ierwinx.escuelita.entities.Alumno;
import com.ierwinx.escuelita.services.AlumnoService;
import com.ierwinx.escuelita.services.CorreoService;

import jakarta.mail.MessagingException;

@Component
public class FelicitacionesTask {
    
    CorreoService correoService;
    AlumnoService alumnoService;
    private static final Logger log = LoggerFactory.getLogger(FelicitacionesTask.class);

    public FelicitacionesTask(CorreoService correoService, AlumnoService alumnoService) {
        this.correoService = correoService;
        this.alumnoService = alumnoService;
    }

    @Scheduled(cron = "${escuela.felicitaciones.cron}", zone = "America/Mexico_City")
    public void felicitaCumple() {
        log.info("Se ejecuta cron diario");

        List<Alumno> alumnos = alumnoService.cumpleanosHoy();
        log.info("hoy se mandaran {} felicitaciones por correo", alumnos.size());
        for(Alumno a: alumnos) {
            try {
                correoService.felicitar(a.getNombre());
            } catch (MessagingException _) {
                log.error("Hay un problema al mandar el correo");
            }
        }
        log.info("Finalizo tarea de felicitaciones");
    }

}

package com.ierwinx.misbds.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ierwinx.misbds.entities.Alumno;
import com.ierwinx.misbds.repositories.AlumnoRepository;

@Service
public class AlumnoService {
    
    private final AlumnoRepository alumnoRepository;

    public AlumnoService(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }

    public List<Alumno> getAllAlumnos() {
        return alumnoRepository.findAll();
    }

    public List<Alumno> obtenerPorGurpoA() {
        return alumnoRepository.findByGradoAndGrupo("3", "A");
    }

    public int contadorAlumnos() {
        return alumnoRepository.contarAlumnosporgrupo();
    }

}

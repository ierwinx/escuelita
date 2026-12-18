package com.ierwinx.misbds.services;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import com.ierwinx.misbds.entities.Alumno;
import com.ierwinx.misbds.models.AlumnoModel;
import com.ierwinx.misbds.repositories.AlumnoRepository;

@Service
public class AlumnoService {
    
    private final AlumnoRepository alumnoRepository;

    public AlumnoService(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }

    public Page<Alumno> getAllAlumnosPaginado(Pageable paginacion) {
        //return alumnoRepository.findAll(PageRequest.of(pagina, 10));
        return alumnoRepository.findAll(paginacion);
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

    public AlumnoModel obtenerporID(Long id) {
        Alumno alumnoEncontrado = alumnoRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Alumno no encontrado: " + id));
        return new AlumnoModel(
            alumnoEncontrado.getNombre(),
            alumnoEncontrado.getApellidos(),
            alumnoEncontrado.getFechaNacimiento(),
            alumnoEncontrado.getMatricula(),
            alumnoEncontrado.getGrado(),
            alumnoEncontrado.getGrupo()
        );
    }

    public Alumno guardar(AlumnoModel alumno) {
        Alumno alumno2 = new Alumno(alumno.nombre(), alumno.apellidos(), alumno.fechaNacimiento(), alumno.matricula(), alumno.grado(), alumno.grupo());
        return alumnoRepository.save(alumno2);
    }

    public Alumno actualizar(AlumnoModel alumno, Long id) {
        Alumno alumnoExistente = alumnoRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Alumno no encontrado: " + id));
        alumnoExistente.setNombre(alumno.nombre());
        alumnoExistente.setApellidos(alumno.apellidos());
        alumnoExistente.setFechaNacimiento(alumno.fechaNacimiento());
        alumnoExistente.setMatricula(alumno.matricula());
        alumnoExistente.setGrado(alumno.grado());
        alumnoExistente.setGrupo(alumno.grupo());
        return alumnoRepository.save(alumnoExistente);
    }

    public void eliminar(Long id) {
        alumnoRepository.deleteById(id);
    }

}
